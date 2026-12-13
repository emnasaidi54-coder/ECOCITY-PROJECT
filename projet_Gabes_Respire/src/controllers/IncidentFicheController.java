package Controllers;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import models.Incident;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;

public class IncidentFicheController {

    @FXML
    private TextField txtIdIncident;

    @FXML
    private Label lblBadgeStatut;

    @FXML
    private Label lblDateCreation;

    @FXML
    private TextArea txtDescription;

    @FXML
    private ListView<String> listHistorique;

    private Incident incidentActuel;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");


    // Chargement de l'incident (appelé depuis IncidentController au clic sur une ligne)


    public void setIncident(Incident incident) {
        this.incidentActuel = incident;
        if (incident == null) {
            return;
        }

        txtIdIncident.setText(incident.getIdIncident());
        txtIdIncident.setEditable(false);  // l'identifiant ne doit jamais être modifié à la main

        if (incident.getSignalement() != null && incident.getSignalement().getDateSignalement() != null) {
            lblDateCreation.setText(incident.getSignalement().getDateSignalement().format(DATE_FORMAT));
        } else {
            lblDateCreation.setText("—");
        }

        rafraichir();
    }

    //Réaffiche description, statut et historique à partir de l'état réel de l'incident
    private void rafraichir() {
        txtDescription.setText(incidentActuel.getDescriptionConfirmee());
        lblBadgeStatut.setText(incidentActuel.consulterEtat());
        listHistorique.getItems().setAll(incidentActuel.getHistorique());
        if (!listHistorique.getItems().isEmpty()) {
            listHistorique.scrollTo(listHistorique.getItems().size() - 1);   // montre la dernière action
        }
    }

    // Actions sur l'incident

    @FXML
    private void onMettreAJourClick(ActionEvent event) {
        if (incidentActuel == null) {
            return;
        }
        try {
            incidentActuel.mettreAJourIncident(txtDescription.getText());
            rafraichir();
            afficherMessage(Alert.AlertType.INFORMATION, "Mise à jour réussie",
                    "La description de l'incident a été mise à jour.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            rafraichir();   // remet dans la zone de texte la description réellement enregistrée
            afficherMessage(Alert.AlertType.WARNING, "Mise à jour impossible", e.getMessage());
        }
    }

    @FXML
    private void onConfirmerClick(ActionEvent event) {
        if (incidentActuel == null) {
            return;
        }
        try {
            incidentActuel.confirmerIncident();
            rafraichir();
            afficherMessage(Alert.AlertType.INFORMATION, "Incident confirmé",
                    "L'incident est désormais en cours de traitement.");
        } catch (IllegalStateException e) {
            afficherMessage(Alert.AlertType.WARNING, "Confirmation impossible", e.getMessage());
        }
    }

    @FXML
    private void onCloturerClick(ActionEvent event) {
        if (incidentActuel == null) {
            return;
        }
        try {
            incidentActuel.cloturerIncident();
            rafraichir();
            afficherMessage(Alert.AlertType.INFORMATION, "Incident clôturé",
                    "Le dossier de l'incident a été clôturé et archivé.");
        } catch (IllegalStateException e) {
            afficherMessage(Alert.AlertType.WARNING, "Clôture impossible", e.getMessage());
        }
    }



    @FXML
    private void onOuvrirPlanificationClick(ActionEvent event) {
        if (incidentActuel == null) {
            return;
        }
        try {
            URL fxml = getClass().getResource("/views/planifier-intervention.fxml");
            if (fxml == null) {
                afficherMessage(Alert.AlertType.WARNING, "Vue introuvable",
                        "Le fichier /views/planifier-intervention.fxml est introuvable.");
                return;
            }
            FXMLLoader loader = new FXMLLoader(fxml);
            Parent root = loader.load();

            InterventionController planifController = loader.getController();
            planifController.setIncident(incidentActuel);

            afficherVue(event, root);
        } catch (IOException e) {
            afficherMessage(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la planification : " + e.getMessage());
        }
    }

    @FXML
    private void onRetourListeClick(ActionEvent event) {
        try {
            URL fxml = getClass().getResource("/views/incident-liste.fxml");
            if (fxml == null) {
                afficherMessage(Alert.AlertType.WARNING, "Vue introuvable",
                        "Le fichier /views/incident-liste.fxml est introuvable.");
                return;
            }
            Parent root = FXMLLoader.load(fxml);//Chargement de l'interface et de ses composants dans un objet racine Parent root
            afficherVue(event, root);
        } catch (IOException e) {
            afficherMessage(Alert.AlertType.ERROR, "Erreur", "Impossible de revenir à la liste : " + e.getMessage());
        }
    }

    // Remplace le contenu de la fenêtre courante par la vue chargée sans en ouvrir une nouvelle
    private void afficherVue(ActionEvent event, Parent root) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    }


    // méthode pour  les alertes
    private void afficherMessage(Alert.AlertType type, String titre, String message) {
        Alert alerte = new Alert(type);//type d'alerte error or warning
        alerte.setTitle(titre);//le titre de l'alerte
        alerte.setHeaderText(null);
        alerte.setContentText(message);//le message à afficher dans l'alerte
        alerte.showAndWait();
    }
}
