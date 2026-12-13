package Controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import models.Incident;
import models.StatutIncident;
import services.Gestion_incidents_interventions;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class IncidentController {

    private static final String TOUS = "Tous les statuts";

    @FXML private ComboBox<String> comboFiltreStatut;
    @FXML private TextField txtRecherche;
    @FXML private TableView<Incident> tableIncidents;
    @FXML private TableColumn<Incident, String> colId;
    @FXML private TableColumn<Incident, String> colDescription;
    @FXML private TableColumn<Incident, String> colStatut;
    @FXML private TableColumn<Incident, String> colDate;

    private static final Gestion_incidents_interventions service = new Gestion_incidents_interventions();
    private static boolean donneesInitialisees = false;

    private final ObservableList<Incident> listeAffichee = FXCollections.observableArrayList();

    public static Gestion_incidents_interventions getService() {
        return service;
    }

    @FXML
    public void initialize() {
        // Données fictives chargées une seule fois
        if (!donneesInitialisees) {
            service.initialiserDonneesFictives();
            donneesInitialisees = true;
        }

        // Relie chaque colonne du tableau à un getter précis de la classe Incident (getIdCourt(), getDescriptionConfirmee(), getEtat(), getDateAffichee())
        colId.setCellValueFactory(new PropertyValueFactory<Incident, String>("idCourt"));
        colDescription.setCellValueFactory(new PropertyValueFactory<Incident, String>("descriptionConfirmee"));
        colStatut.setCellValueFactory(new PropertyValueFactory<Incident, String>("etat"));
        colDate.setCellValueFactory(new PropertyValueFactory<Incident, String>("dateAffichee"));
        tableIncidents.setItems(listeAffichee);

        // Liste des statuts
        comboFiltreStatut.getItems().add(TOUS);
        for (StatutIncident statut : StatutIncident.values()) {
            comboFiltreStatut.getItems().add(statut.getLibelle());
        }
        comboFiltreStatut.getSelectionModel().selectFirst();

        appliquerFiltres();
    }

    @FXML
    private void onFiltreChange() {
        appliquerFiltres();
    }

    @FXML
    private void onRechercheChange() {
        appliquerFiltres();
    }

    // Clic sur une ligne : la fiche de l'incident s'ouvre
    @FXML
    private void onLigneClick() {
        Incident incident = tableIncidents.getSelectionModel().getSelectedItem();
        if (incident != null) {
            ouvrirFicheIncident(incident);
        }
    }

    @FXML
    private void onRetourClick(ActionEvent event) {
        try {
            URL fxml = getClass().getResource("/views/dashboard-agent.fxml");
            if (fxml == null) {
                afficherErreur("Vue introuvable : /views/dashboard-agent.fxml");
                return;
            }
            Parent root = FXMLLoader.load(fxml);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            afficherErreur("Impossible de revenir au tableau de bord : " + e.getMessage());
        }
    }

    private void appliquerFiltres() {
        String saisie = txtRecherche.getText().trim().toLowerCase();

        List<Incident> resultat = new ArrayList<>();
        for (Incident incident : service.rechercherIncidentsParStatut(statutChoisi())) {
            if (saisie.isEmpty() || incident.getIdIncident().toLowerCase().contains(saisie)) {
                resultat.add(incident);
            }
        }
        listeAffichee.setAll(resultat);
    }

    // Retourne le statut choisi, ou null pour « Tous les statuts »
    private StatutIncident statutChoisi() {
        String choix = comboFiltreStatut.getValue();
        if (choix == null || choix.equals(TOUS)) {
            return null;
        }
        for (StatutIncident statut : StatutIncident.values()) {
            if (statut.getLibelle().equals(choix)) {
                return statut;
            }
        }
        return null;
    }

    private void ouvrirFicheIncident(Incident incident) {
        try {
            URL fxml = getClass().getResource("/views/incident-fiche.fxml");
            if (fxml == null) {
                afficherErreur("Vue introuvable : /views/incident-fiche.fxml\n"
                        + "Vérifiez son emplacement dans le dossier resources.");
                tableIncidents.getSelectionModel().clearSelection();
                return;
            }
            FXMLLoader loader = new FXMLLoader(fxml);
            Parent root = loader.load();

            IncidentFicheController ficheController = loader.getController();
            ficheController.setIncident(incident);

            Stage stage = (Stage) tableIncidents.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            afficherErreur("Impossible d'ouvrir la fiche : " + e.getMessage());
            tableIncidents.getSelectionModel().clearSelection();
        }
    }

    private void afficherErreur(String message) {
        Alert alerte = new Alert(Alert.AlertType.ERROR, message);
        alerte.setTitle("Erreur");
        alerte.setHeaderText(null);
        alerte.showAndWait();
    }
}