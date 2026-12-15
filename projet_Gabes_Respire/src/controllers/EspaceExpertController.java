package controllers;

import java.io.IOException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import models.Expert;
import models.GestionnaireAcces;
import models.Incident;
import models.Utilisateur;
import services.Gestion_incidents_interventions;
import services.LaboratoireFichier;
import services.LaboratoireService;
import services.TacheDeDouis.AlerteService;
import services.TacheDeDouis.NotificationService;
import views.AnalyseView;
import views.EvaluationView;
import views.PrelevementView;

public class EspaceExpertController {

    private enum OngletActif {
        PRELEVEMENTS,
        ANALYSES,
        EVALUATION,
        NOTIFICATIONS
    }

    private static final String STYLE_ONGLET_ACTIF =
            "-fx-background-color: #0E6B50; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                    + "-fx-font-size: 13px; -fx-background-radius: 8; -fx-padding: 9 12 9 12; -fx-cursor: hand;";

    private static final String STYLE_ONGLET_INACTIF =
            "-fx-background-color: transparent; -fx-text-fill: #4A5550; "
                    + "-fx-font-size: 13px; -fx-background-radius: 8; -fx-padding: 9 12 9 12; -fx-cursor: hand;";

    // Services uniques partagés avec le reste de l'application
    private static final LaboratoireService laboratoireService = LaboratoireFichier.ouvrir("donnees_labo.dat");
    private static final NotificationService notificationService = NotificationService.getInstance();
    private static final AlerteService alerteService = new AlerteService(notificationService);

    public static LaboratoireService getLaboratoireService() {
        return laboratoireService;
    }

    public static NotificationService getNotificationService() {
        return notificationService;
    }

    public static AlerteService getAlerteService() {
        return alerteService;
    }

    @FXML private Label lblExpertNom;
    @FXML private Label lblDomaine;
    @FXML private Button btnTabPrelevements;
    @FXML private Button btnTabAnalyses;
    @FXML private Button btnTabEvaluation;
    @FXML private Button btnTabNotifications;
    @FXML private HBox barreIncident;
    @FXML private ComboBox<Incident> cbIncident;
    @FXML private StackPane zoneContenu;

    private Expert expertCourant;
    private Incident incidentCourant;
    private OngletActif ongletActif = OngletActif.PRELEVEMENTS;

    private PrelevementController prelevementController;
    private AnalyseController analyseController;
    private EvaluationRisqueController evaluationController;

    @FXML
    public void initialize() {
        // 1. Contrôleurs métier branchés sur les services partagés
        this.prelevementController = new PrelevementController(laboratoireService);
        this.analyseController = new AnalyseController(laboratoireService);
        this.evaluationController = new EvaluationRisqueController(laboratoireService, alerteService);

        // 2. Identification de l'expert connecté
        Utilisateur u = GestionnaireAcces.getUtilisateurConnecte();
        if (u instanceof Expert) {
            setExpert((Expert) u);
        } else {
            Expert demo = new Expert(
                    "EXP-01", "Ben Salah", "Sami", "sami.bensalah@gabes-respire.tn",
                    "expert123", "+216 55 333 444", "Eau & Chimie environnementale");
            setExpert(demo);
        }

        // 3. Chargement des incidents depuis Gestion_incidents_interventions
        configurerComboIncident();
        chargerIncidents();

        // 4. Affichage initial sur l'onglet Prélèvements
        afficherOngletActif();
    }

    public void setExpert(Expert expert) {
        this.expertCourant = expert;
        lblExpertNom.setText(expert.getPrenom() + " " + expert.getNom());
        lblDomaine.setText("Domaine d'expertise : " + expert.getDomaineExpertise());
        actualiserBadgeNotifications();
    }

    private void configurerComboIncident() {
        cbIncident.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Incident item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : formaterIncident(item));
            }
        });
        cbIncident.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Incident item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : formaterIncident(item));
            }
        });
    }

    private String formaterIncident(Incident inc) {
        String loc = (inc.getSignalement() != null && inc.getSignalement().getLocalisation() != null)
                ? " — " + inc.getSignalement().getLocalisation()
                : "";
        return inc.getIdIncident() + loc;
    }

    private void chargerIncidents() {
        Gestion_incidents_interventions gestionIncidents = IncidentController.getService();
        if (gestionIncidents.getIncidents().isEmpty()) {
            gestionIncidents.initialiserDonneesFictives();
        }
        List<Incident> incidents = gestionIncidents.getIncidents();
        cbIncident.setItems(FXCollections.observableArrayList(incidents));
        if (!incidents.isEmpty()) {
            cbIncident.getSelectionModel().selectFirst();
            this.incidentCourant = cbIncident.getValue();
        }
    }

    @FXML
    private void handleChangerIncident() {
        Incident selection = cbIncident.getValue();
        if (selection != null && selection != incidentCourant) {
            this.incidentCourant = selection;
            afficherOngletActif();
        }
    }

    @FXML
    private void handleAfficherPrelevements() {
        ongletActif = OngletActif.PRELEVEMENTS;
        afficherOngletActif();
    }

    @FXML
    private void handleAfficherAnalyses() {
        ongletActif = OngletActif.ANALYSES;
        afficherOngletActif();
    }

    @FXML
    private void handleAfficherEvaluation() {
        ongletActif = OngletActif.EVALUATION;
        afficherOngletActif();
    }

    @FXML
    private void handleAfficherNotifications() {
        ongletActif = OngletActif.NOTIFICATIONS;
        afficherOngletActif();
    }

    private void afficherOngletActif() {
        mettreAJourStyleBoutons();
        actualiserBadgeNotifications();

        boolean estNotifications = (ongletActif == OngletActif.NOTIFICATIONS);
        if (barreIncident != null) {
            barreIncident.setVisible(!estNotifications);
            barreIncident.setManaged(!estNotifications);
        }

        if (estNotifications) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/notifications.fxml"));
                Parent vueNotifs = loader.load();
                NotificationController ctrl = loader.getController();
                ctrl.setUtilisateur(expertCourant);
                zoneContenu.getChildren().setAll(vueNotifs);
            } catch (IOException e) {
                zoneContenu.getChildren().setAll(new Label("Erreur de chargement des notifications : " + e.getMessage()));
            }
            return;
        }

        if (incidentCourant == null) {
            Label msg = new Label("Aucun incident disponible.");
            msg.setStyle("-fx-font-size: 14px; -fx-text-fill: #6B7570; -fx-padding: 30;");
            zoneContenu.getChildren().setAll(msg);
            return;
        }

        switch (ongletActif) {
            case PRELEVEMENTS:
                PrelevementView vuePrelevement = new PrelevementView(
                        prelevementController, laboratoireService, incidentCourant);
                vuePrelevement.getRoot().setPadding(Insets.EMPTY);
                zoneContenu.getChildren().setAll(vuePrelevement.getRoot());
                break;

            case ANALYSES:
                AnalyseView vueAnalyse = new AnalyseView(
                        analyseController, laboratoireService, incidentCourant, expertCourant);
                vueAnalyse.getRoot().setPadding(Insets.EMPTY);
                zoneContenu.getChildren().setAll(vueAnalyse.getRoot());
                break;

            case EVALUATION:
                EvaluationView vueEvaluation = new EvaluationView(
                        evaluationController, laboratoireService, incidentCourant, expertCourant);
                vueEvaluation.getRoot().setPadding(Insets.EMPTY);
                zoneContenu.getChildren().setAll(vueEvaluation.getRoot());
                break;

            default:
                break;
        }
    }

    private void mettreAJourStyleBoutons() {
        btnTabPrelevements.setStyle(ongletActif == OngletActif.PRELEVEMENTS ? STYLE_ONGLET_ACTIF : STYLE_ONGLET_INACTIF);
        btnTabAnalyses.setStyle(ongletActif == OngletActif.ANALYSES ? STYLE_ONGLET_ACTIF : STYLE_ONGLET_INACTIF);
        btnTabEvaluation.setStyle(ongletActif == OngletActif.EVALUATION ? STYLE_ONGLET_ACTIF : STYLE_ONGLET_INACTIF);
        if (btnTabNotifications != null) {
            btnTabNotifications.setStyle(ongletActif == OngletActif.NOTIFICATIONS ? STYLE_ONGLET_ACTIF : STYLE_ONGLET_INACTIF);
        }
    }

    private void actualiserBadgeNotifications() {
        if (btnTabNotifications != null && expertCourant != null && expertCourant.getId() != null) {
            int nonLues = notificationService.compterNonLues(expertCourant.getId());
            btnTabNotifications.setText(nonLues > 0 ? "Notifications (" + nonLues + ")" : "Notifications");
        }
    }

    @FXML
    private void handleChangerEspace() {
        GestionnaireAcces.fermerSession();
        Stage stage = (Stage) lblExpertNom.getScene().getWindow();
        ConnexionController.getInstance().afficher(stage);
    }
}