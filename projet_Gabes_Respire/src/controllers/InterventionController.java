package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;

import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import models.AgentIntervenant;
import models.Incident;
import models.Intervention;
import services.Gestion_incidents_interventions;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
//view "planifier-intervention": crée une intervention, la planifie et lui affecte un agent

public class InterventionController {

    @FXML
    private TextField txtIdIncident;

    @FXML
    private ComboBox<AgentIntervenant> comboAgent;

    @FXML
    private DatePicker dateIntervention;

    @FXML
    private TextField txtLieu;

    @FXML
    private TextArea txtDescription;

    private Incident incidentActuel;

    @FXML
    public void initialize() {
        Gestion_incidents_interventions service = IncidentController.getService();


        if (service.getAgents().isEmpty()) {
            service.initialiserDonneesFictives();
        }

            comboAgent.getItems().clear();

            for (AgentIntervenant agent : service.getAgents()) {
                comboAgent.getItems().add(agent);
            }



        txtIdIncident.setEditable(false);   // l'identifiant vient de la fiche, il ne se saisit pas
    }

    // remplit automatiquement l'ID de l'incident à planifier.
    public void setIncident(Incident incident) {
        this.incidentActuel = incident;
        if (incident != null) {
            txtIdIncident.setText(incident.getIdIncident());
        }
    }

    @FXML
    private void onPlanifierClick(ActionEvent event) {
        if (incidentActuel == null) {
            afficherMessage(Alert.AlertType.WARNING, "Incident manquant",
                    "Aucun incident n'est associé à cette planification.");
            return;
        }

        // contrôle de  saisie
        LocalDate jour = dateIntervention.getValue();
        if (jour == null) {
            afficherMessage(Alert.AlertType.WARNING, "Date obligatoire",
                    "Veuillez sélectionner une date prévue pour l'intervention.");
            return;
        }
        if (jour.isBefore(LocalDate.now())) {
            afficherMessage(Alert.AlertType.WARNING, "Date invalide",
                    "Impossible de planifier une intervention dans le passé.");
            return;
        }

        String lieu = txtLieu.getText().trim();
        if (lieu.isEmpty()) {
            afficherMessage(Alert.AlertType.WARNING, "Lieu obligatoire",
                    "Veuillez indiquer le lieu de l'intervention.");
            return;
        }

        String description = txtDescription.getText();
        AgentIntervenant agent = comboAgent.getValue();
        LocalDateTime dateHeure = calculerDateHeure(jour);

        // L'agent est-il libre à ce créneau
        if (agent != null && !agent.estDisponible(dateHeure, null)) {
            afficherMessage(Alert.AlertType.WARNING, "Agent indisponible",
                    "L'agent " + agent.getPrenom() + " " + agent.getNom()
                            + " a déjà une intervention sur ce créneau.");
            return;
        }

        // Création, planification, affectation
        try {
            String idIntervention = "INT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            Intervention intervention = new Intervention(idIntervention, incidentActuel, description);
            intervention.planifier(dateHeure, lieu);
            if (agent != null) {
                intervention.affecterAgent(agent);
            }

            afficherMessage(Alert.AlertType.INFORMATION, "Intervention planifiée",
                    "L'intervention " + idIntervention + " a été planifiée et enregistrée avec succès.");

            onRetourClick(event);

        } catch (IllegalArgumentException | IllegalStateException e) {
            afficherMessage(Alert.AlertType.WARNING, "Planification impossible", e.getMessage());
        }
    }

    //Le formulaire n'a pas de champ heure : on prend 09:00 le jour choisi ou dans une heure si le jour choisi est aujourd'hui
    private LocalDateTime calculerDateHeure(LocalDate jour) {
        if (jour.isEqual(LocalDate.now())) {
            return LocalDateTime.now().plusHours(1);
        }
        return LocalDateTime.of(jour, LocalTime.of(9, 0));
    }


    @FXML
    private void onRetourClick(ActionEvent event) {
        try {
            URL fxml = getClass().getResource("/views/incident-fiche.fxml");
            if (fxml == null) {
                afficherMessage(Alert.AlertType.WARNING, "Vue introuvable",
                        "Le fichier /views/incident-fiche.fxml est introuvable.");
                return;
            }
            FXMLLoader loader = new FXMLLoader(fxml);
            Parent root = loader.load();

            IncidentFicheController ficheController = loader.getController();
            ficheController.setIncident(this.incidentActuel);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            afficherMessage(Alert.AlertType.ERROR, "Erreur",
                    "Impossible de revenir à la fiche incident : " + e.getMessage());
        }
    }



    private void afficherMessage(Alert.AlertType type, String titre, String message) {
        Alert alerte = new Alert(type);
        alerte.setTitle(titre);
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }


}
