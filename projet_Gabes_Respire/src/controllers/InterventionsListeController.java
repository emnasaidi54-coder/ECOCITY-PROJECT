package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import models.Intervention;
import services.Gestion_incidents_interventions;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;

public class InterventionsListeController {

    @FXML
    private TableView<Intervention> tableInterventions;

    @FXML
    private TableColumn<Intervention, String> colId;

    @FXML
    private TableColumn<Intervention, String> colLieu;

    @FXML
    private TableColumn<Intervention, String> colDate;

    @FXML
    private TableColumn<Intervention, String> colAgent;

    @FXML
    private TableColumn<Intervention, String> colEtat;

    private final ObservableList<Intervention> listeInterventions = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        Gestion_incidents_interventions service = IncidentController.getService();
        if (service.getIncidents().isEmpty()) {
            service.initialiserDonneesFictives();
        }

        // Liaison des colonnes avec les getters de Intervention
        colId.setCellValueFactory(new PropertyValueFactory<Intervention, String>("idIntervention"));
        colLieu.setCellValueFactory(new PropertyValueFactory<Intervention, String>("lieu"));
        colDate.setCellValueFactory(new PropertyValueFactory<Intervention, String>("dateAffichee"));
        colAgent.setCellValueFactory(new PropertyValueFactory<Intervention, String>("agentAffiche"));
        colEtat.setCellValueFactory(new PropertyValueFactory<Intervention, String>("statutAffiche"));

        tableInterventions.setItems(listeInterventions);

        // Chargement automatique des interventions dès l'ouverture de l'interface
        chargerInterventions();
    }

    private void chargerInterventions() {
        Gestion_incidents_interventions service = IncidentController.getService();
        listeInterventions.setAll(service.getToutesInterventions());
        tableInterventions.refresh();
    }

    @FXML
    private void onDemarrerClick(ActionEvent event) {
        Intervention selectionnee = tableInterventions.getSelectionModel().getSelectedItem();
        if (selectionnee == null) {
            afficherMessage(Alert.AlertType.WARNING, "Aucune sélection",
                    "Veuillez sélectionner une intervention dans le tableau.");
            return;
        }

        try {
            selectionnee.demarrerIntervention();
            tableInterventions.refresh();
            afficherMessage(Alert.AlertType.INFORMATION, "Intervention démarrée",
                    "L'intervention " + selectionnee.getIdIntervention() + " est maintenant en cours.");
        } catch (IllegalStateException e) {
            afficherMessage(Alert.AlertType.WARNING, "Démarrage impossible", e.getMessage());
        }
    }

    @FXML
    private void onRedigerCompteRenduClick(ActionEvent event) {
        Intervention selectionnee = tableInterventions.getSelectionModel().getSelectedItem();
        if (selectionnee == null) {
            afficherMessage(Alert.AlertType.WARNING, "Aucune sélection", "Veuillez sélectionner une intervention pour rédiger son compte rendu.");
            return;
        }

        TextInputDialog dialogue = new TextInputDialog();
        dialogue.setTitle("Compte rendu d'intervention");
        dialogue.setHeaderText("Intervention " + selectionnee.getIdIntervention() + " — " + selectionnee.getLieu());
        dialogue.setContentText("Observations terrain :");
        dialogue.getDialogPane().setStyle("-fx-background-color: #FFFBF0; -fx-font-family: 'Segoe UI', sans-serif;");

        Optional<String> resultat = dialogue.showAndWait();
        if (resultat.isPresent()) {
            try {
                selectionnee.ajouterCompteRendu(resultat.get());
                tableInterventions.refresh();
                afficherMessage(Alert.AlertType.INFORMATION, "Compte rendu enregistré",
                        "Les observations ont été ajoutées à l'intervention " + selectionnee.getIdIntervention() + ".");
            } catch (IllegalStateException | IllegalArgumentException e) {
                afficherMessage(Alert.AlertType.WARNING, "Enregistrement impossible", e.getMessage());
            }
        }
    }

    @FXML
    private void onTerminerClick(ActionEvent event) {
        Intervention selectionnee = tableInterventions.getSelectionModel().getSelectedItem();
        if (selectionnee == null) {
            afficherMessage(Alert.AlertType.WARNING, "Aucune sélection",
                    "Veuillez sélectionner une intervention dans le tableau.");
            return;
        }

        try {
            selectionnee.terminerIntervention();
            tableInterventions.refresh();
            afficherMessage(Alert.AlertType.INFORMATION, "Intervention terminée",
                    "L'intervention " + selectionnee.getIdIntervention() + " a été clôturée avec succès.");
        } catch (IllegalStateException e) {
            afficherMessage(Alert.AlertType.WARNING, "Clôture impossible", e.getMessage());
        }
    }

    @FXML
    private void onRetourClick(ActionEvent event) {
        try {
            URL fxml = getClass().getResource("/views/EspaceAgentView.fxml");
            if (fxml == null) {
                afficherMessage(Alert.AlertType.WARNING, "Vue introuvable",
                        "Le fichier /views/EspaceAgentView.fxml est introuvable.");
                return;
            }
            Parent root = FXMLLoader.load(fxml);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            afficherMessage(Alert.AlertType.ERROR, "Erreur",
                    "Impossible de revenir à l'écran précédent : " + e.getMessage());
        }
    }

    private void afficherMessage(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setStyle("-fx-background-color: #FFFBF0; -fx-font-family: 'Segoe UI', sans-serif;");
        alert.showAndWait();
    }
}
