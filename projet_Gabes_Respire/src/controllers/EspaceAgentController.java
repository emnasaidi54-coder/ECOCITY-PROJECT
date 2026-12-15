package controllers;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import models.AgentIntervenant;
import models.GestionnaireAcces;
import models.Intervention;
import models.Utilisateur;
import services.TacheDeDouis.NotificationService;

public class EspaceAgentController {

    private static final String STYLE_MENU_ACTIF =
            "-fx-background-color: #0E6B50; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                    + "-fx-font-size: 13px; -fx-background-radius: 8; -fx-padding: 9 12 9 12; -fx-cursor: hand;";

    private static final String STYLE_MENU_INACTIF =
            "-fx-background-color: transparent; -fx-text-fill: #4A5550; "
                    + "-fx-font-size: 13px; -fx-background-radius: 8; -fx-padding: 9 12 9 12; -fx-cursor: hand;";

    @FXML private Label lblAgentNom;
    @FXML private Label lblSpecialite;
    @FXML private Label lblNbInterventions;
    @FXML private TextField txtIdSignalement;
    @FXML private CheckBox chkInfosCompletes;
    @FXML private Label lblResultatVerification;
    @FXML private DatePicker dpCreneau;
    @FXML private ComboBox<String> cbHeure;
    @FXML private ComboBox<String> cbNouveauStatut;
    @FXML private Label lblResultatDispo;
    @FXML private ListView<String> lvInterventions;
    @FXML private BorderPane borderPanePrincipal;

    @FXML private Button btnAccueil;
    @FXML private Button btnTableauDeBord;
    @FXML private Button btnSignalements;
    @FXML private Button interventions;
    @FXML private Button listeincident;
    @FXML private Button btnNotifications;

    private Node vueTableauDeBord;
    private Button boutonCentreActif;
    private AgentIntervenant agentCourant;

    @FXML
    public void initialize() {
        if (borderPanePrincipal != null) {
            vueTableauDeBord = borderPanePrincipal.getCenter();
        }
        boutonCentreActif = btnTableauDeBord;
        activerBoutonMenu(btnTableauDeBord);

        cbHeure.setItems(FXCollections.observableArrayList("08:00", "10:00", "14:00", "16:00"));
        cbHeure.getSelectionModel().select("09:00");
        cbNouveauStatut.setItems(FXCollections.observableArrayList("PLANIFIEE", "EN_COURS", "TERMINEE"));
        cbNouveauStatut.getSelectionModel().select("EN_COURS");
        dpCreneau.setValue(LocalDate.now().plusDays(1));

        Utilisateur u = GestionnaireAcces.getUtilisateurConnecte();
        if (u instanceof AgentIntervenant) {
            setAgent((AgentIntervenant) u);
        } else {
            AgentIntervenant demo = new AgentIntervenant(
                    "AG-01", "Trabelsi", "Salma", "salma.trabelsi@gabes-respire.tn",
                    "agent123", "+216 55 111 222", "Qualité de l'air & Contrôle industriel");
            setAgent(demo);
        }
    }

    public void setAgent(AgentIntervenant agent) {
        this.agentCourant = agent;
        lblAgentNom.setText("Agent : " + agent.getPrenom() + " " + agent.getNom());
        lblSpecialite.setText("Une vue d'ensemble pour agir ensemble · Spécialité : " + agent.getSpecialite());
        rafraichirListeInterventions();
        actualiserBadgeNotifications();
    }

    private void activerBoutonMenu(Button boutonActif) {
        Button[] boutons = {
                btnAccueil, btnTableauDeBord, btnSignalements, interventions, listeincident, btnNotifications
        };
        for (Button b : boutons) {
            if (b != null) {
                b.setStyle(b == boutonActif ? STYLE_MENU_ACTIF : STYLE_MENU_INACTIF);
            }
        }
    }

    private void rafraichirListeInterventions() {
        lvInterventions.getItems().clear();
        if (agentCourant != null && !agentCourant.getInterventions().isEmpty()) {
            for (Intervention i : agentCourant.getInterventions()) {
                lvInterventions.getItems().add(i.toString());
            }
            lblNbInterventions.setText(String.valueOf(agentCourant.getInterventions().size()));
        } else {
            lvInterventions.getItems().addAll(
                    "[SG-0248] Odeur inhabituelle — Chott Essalem (À vérifier)",
                    "[SG-0246] Rejet liquide — Oued Gabès (En cours d'inspection)",
                    "[SG-0245] Fumée industrielle — Zone Ghannouch (Planifiée)");
            lblNbInterventions.setText(agentCourant != null ? String.valueOf(agentCourant.getInterventions().size()) : "0");
        }
    }

    @FXML
    private void handleVerifierSignalement() {
        String id = txtIdSignalement.getText();
        boolean complet = chkInfosCompletes.isSelected();
        boolean valide = agentCourant.verifierSignalement(id, complet);

        if (valide) {
            lblResultatVerification.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0E6B50;");
            lblResultatVerification.setText("Signalement " + id.trim() + " recevable : prêt pour intervention terrain.");
        } else {
            lblResultatVerification.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #C53030;");
            lblResultatVerification.setText("Signalement non recevable : identifiant manquant ou dossier incomplet.");
        }
    }

    @FXML
    private void handleVerifierDispo() {
        LocalDate date = dpCreneau.getValue() != null ? dpCreneau.getValue() : LocalDate.now();
        String heureStr = cbHeure.getValue() != null ? cbHeure.getValue() : "10:00";
        LocalTime heure = LocalTime.parse(heureStr);
        LocalDateTime creneau = LocalDateTime.of(date, heure);

        boolean dispo = agentCourant.estDisponible(creneau, null);
        if (dispo) {
            lblResultatDispo.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0E6B50;");
            lblResultatDispo.setText("Disponible le " + date + " à " + heureStr + " : mission assignable.");
        } else {
            lblResultatDispo.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #C53030;");
            lblResultatDispo.setText("Indisponible le " + date + " : l'agent a déjà une intervention active ce jour-là.");
        }
    }

    @FXML
    private void handleMajStatut() {
        String id = (txtIdSignalement.getText() == null || txtIdSignalement.getText().isBlank())
                ? "SG-0248" : txtIdSignalement.getText().trim();
        String statut = cbNouveauStatut.getValue();
        agentCourant.mettreAJourStatut(id, statut);
        lvInterventions.getItems().add(0, "[" + id + "] Statut mis à jour par " + agentCourant.getNom() + " -> " + statut);
        lblResultatDispo.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0E6B50;");
        lblResultatDispo.setText("Statut du dossier " + id + " passé à " + statut + ".");
    }

    @FXML
    private void handleChangerEspace() {
        GestionnaireAcces.fermerSession();
        Stage stage = (Stage) lblAgentNom.getScene().getWindow();
        ConnexionController.getInstance().afficher(stage);
    }

    @FXML
    private void ouvrirSignalements() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ListeSignalementsView.fxml"));
            Parent root = loader.load();

            ListeSignalementsController ctrl = loader.getController();
            ctrl.configurerUtilisateur(true, null);

            borderPanePrincipal.setCenter(root);
            boutonCentreActif = btnSignalements;
            activerBoutonMenu(btnSignalements);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void ouvrirTableauDeBord() {
        if (borderPanePrincipal != null && vueTableauDeBord != null) {
            borderPanePrincipal.setCenter(vueTableauDeBord);
        }
        boutonCentreActif = btnTableauDeBord;
        activerBoutonMenu(btnTableauDeBord);
        actualiserBadgeNotifications();
    }

    @FXML
    private void ouvrirInterventions(ActionEvent event) {
        activerBoutonMenu(interventions);
        changerVue(event, "/views/interventions-liste.fxml");
    }

    @FXML
    private void ouvrirCarteIncidents(ActionEvent event) {
        activerBoutonMenu(listeincident);
        changerVue(event, "/views/incident-liste.fxml");
    }

    @FXML
    private void ouvrirNotifications() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/notifications.fxml"));
            Parent root = loader.load();

            NotificationController ctrl = loader.getController();
            String idActeur = (agentCourant != null && agentCourant.getId() != null)
                    ? agentCourant.getId()
                    : "AG-01";
            ctrl.setIdUtilisateur(idActeur);

            activerBoutonMenu(btnNotifications);

            Stage stage = new Stage();
            stage.setTitle("Gabès Respire — Mes notifications (Agent)");
            stage.setScene(new Scene(root, 960, 620));
            stage.setOnHidden(e -> {
                actualiserBadgeNotifications();
                activerBoutonMenu(boutonCentreActif);
            });
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void actualiserBadgeNotifications() {
        if (btnNotifications != null && agentCourant != null && agentCourant.getId() != null) {
            int nonLues = NotificationService.getInstance().compterNonLues(agentCourant.getId());
            btnNotifications.setText(nonLues > 0 ? "Notifications (" + nonLues + ")" : "Notifications");
        }
    }

    private void changerVue(ActionEvent event, String cheminFxml) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(cheminFxml));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}