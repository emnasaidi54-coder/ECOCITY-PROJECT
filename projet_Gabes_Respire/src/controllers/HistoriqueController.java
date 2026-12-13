package controllers;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import models.Citoyen;
import models.Signalement;
import models.SignalementAir;
import models.SignalementMarin;
import models.SignalementSecuriteAlimentaire;
import models.StatutSignalement;

public class HistoriqueController {

    //éléments de HistoriqueView.fxml
    @FXML private TableView<Signalement> tableSignalements;
    @FXML private TableColumn<Signalement, String> colId;
    @FXML private TableColumn<Signalement, String> colType;
    @FXML private TableColumn<Signalement, String> colStatut;
    @FXML private TableColumn<Signalement, String> colDate;
    @FXML private TableColumn<Signalement, String> colLieu;
    @FXML private TableColumn<Signalement, String> colDescription;
    @FXML private ComboBox<String> comboFiltre;
    @FXML private Label labelDetailTitre;
    @FXML private Label labelDetailTexte;
    @FXML private Label labelMessage;
    @FXML private Button boutonSupprimer;
    @FXML private Button menuAccueil;
    @FXML private Button menuNotifications;
    @FXML private Button menuProfil;
    @FXML private Button boutonDeconnexion;


    private Stage stage;
    private ConnexionController connexionController;
    private Citoyen citoyen;
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRENCH);

    public HistoriqueController(Stage stage, ConnexionController connexionController, Citoyen citoyen) {
        this.stage = stage;
        this.connexionController = connexionController;
        this.citoyen = citoyen;
    }

    // charge HistoriqueView.fxml et l'affiche
    public void afficher() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/HistoriqueView.fxml"));
            loader.setController(this);
            Parent racine = loader.load();
            stage.setScene(new Scene(racine));
            stage.setTitle("Gabès Respire - Mes signalements");
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger HistoriqueView.fxml", e);
        }
    }

    @FXML
    private void initialize() {
        // contenu des colonnes
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdSignalement()));
        colType.setCellValueFactory(c -> new SimpleStringProperty(typeDe(c.getValue())));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(libelle(c.getValue().getStatut())));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateSignalement() == null ? "-" : c.getValue().getDateSignalement().format(format)));
        colLieu.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLocalisation()));
        colDescription.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));

        // filtre par statut
        comboFiltre.setItems(FXCollections.observableArrayList(
                "Tous", "Nouveau", "En cours", "Traité", "Rejeté"));
        comboFiltre.setValue("Tous");
        comboFiltre.setOnAction(e -> rafraichir());

        // sélection d'une ligne : affiche le détail
        tableSignalements.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancien, selectionne) -> afficherDetail(selectionne));

        // menu et boutons
        menuAccueil.setOnAction(e -> new EspaceCitoyenController(stage, connexionController, citoyen).afficher());
        menuProfil.setOnAction(e -> new ProfilController(stage, connexionController, citoyen).afficher());
        menuNotifications.setOnAction(e -> onNotifications());
        boutonSupprimer.setOnAction(e -> onSupprimer());
        boutonDeconnexion.setOnAction(e -> {
            citoyen.seDeconnecter();
            connexionController.afficher(stage);
        });

        rafraichir();
    }

    // recharge le tableau selon le filtre choisi
    private void rafraichir() {
        String filtre = comboFiltre.getValue();
        //comboFiltre : c'est un ComboBox, une liste déroulante dans ton interface
        List<Signalement> affiches = new ArrayList<>();
        for (Signalement s : citoyen.consulterSignalements()) {
            if ("Tous".equals(filtre) || libelle(s.getStatut()).equals(filtre)) {
                affiches.add(s);
            }
        }
        tableSignalements.setItems(FXCollections.observableArrayList(affiches));
        afficherDetail(tableSignalements.getSelectionModel().getSelectedItem());
    }

    // affiche le détail du signalement sélectionné
    private void afficherDetail(Signalement s) {
        if (s == null) {
            labelDetailTitre.setText("Sélectionnez un signalement pour voir son détail.");
            labelDetailTexte.setText("");
            boutonSupprimer.setDisable(true);
            return;
        }
        labelDetailTitre.setText(s.getIdSignalement() + " · " + typeDe(s) + " · " + libelle(s.getStatut()));
        labelDetailTexte.setText(precision(s) + "\n" + s.getDescription()
                + "\nPièces jointes : " + s.getPiecesJointes().size());
        // suppression autorisée seulement si le signalement est encore NOUVEAU
        boutonSupprimer.setDisable(s.getStatut() != StatutSignalement.NOUVEAU);
    }

    // bouton "Supprimer ce signalement"
    private void onSupprimer() {
        Signalement s = tableSignalements.getSelectionModel().getSelectedItem();
        if (s == null) {
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le signalement " + s.getIdSignalement() + " ?", ButtonType.YES, ButtonType.NO);
        confirmation.setHeaderText(null);
        Optional<ButtonType> reponse = confirmation.showAndWait();
        if (reponse.isPresent() && reponse.get() == ButtonType.YES) {
            try {
                citoyen.supprimerSignalement(s.getIdSignalement());
                afficherMessage("Signalement supprimé.", true);
                rafraichir();
            } catch (IllegalStateException | IllegalArgumentException ex) {
                afficherMessage(ex.getMessage(), false);
            }
        }
    }

    private void onNotifications() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/notifications.fxml"));
            Parent racine = loader.load();   // fx:controller est dans son FXML
            Stage fenetre = new Stage();
            fenetre.initOwner(stage);
            fenetre.setTitle("Gabès Respire - Notifications");
            fenetre.setScene(new Scene(racine, 900, 650));
            fenetre.show();
        } catch (IOException e) {
            afficherMessage("Impossible d'ouvrir les notifications.", false);
        }
    }

    private String typeDe(Signalement s) {
        if (s instanceof SignalementAir) return "Air";
        if (s instanceof SignalementMarin) return "Marin";
        if (s instanceof SignalementSecuriteAlimentaire) return "Sécurité alimentaire";
        return "Autre";
    }

    // l'attribut propre à chaque type
    private String precision(Signalement s) {
        if (s instanceof SignalementAir a) return "Type d'observation : " + a.getTypeObservation();
        if (s instanceof SignalementMarin m) return "Zone littorale : " + m.getZoneLittorale();
        if (s instanceof SignalementSecuriteAlimentaire sa) return "Produit concerné : " + sa.getProduitConcerne();
        return "";
    }

    private String libelle(StatutSignalement statut) {
        switch (statut) {
            case NOUVEAU:  return "Nouveau";
            case EN_COURS: return "En cours";
            case TRAITE:   return "Traité";
            default:       return "Rejeté";
        }
    }

    private void afficherMessage(String message, boolean succes) {
        labelMessage.setStyle(succes
                ? "-fx-text-fill: #2E7D32; -fx-font-weight: bold;"
                : "-fx-text-fill: #B83227; -fx-font-weight: bold;");
        labelMessage.setText(message);
    }
}