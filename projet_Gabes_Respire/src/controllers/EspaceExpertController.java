package controllers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import models.Expert;
import models.GestionnaireAcces;
import models.Utilisateur;

public class EspaceExpertController {

    @FXML private Label lblExpertNom;
    @FXML private Label lblDomaine;
    @FXML private Label lblNbValidations;
    @FXML private ListView<String> lvEchantillons;
    @FXML private DatePicker dpDateAnalyse;
    @FXML private ComboBox<String> cbHeureAnalyse;
    @FXML private Label lblDispoExpert;
    @FXML private Label lblNiveauRisque;
    @FXML private TextField txtIdIncident;
    @FXML private TextField txtValeurMesuree;
    @FXML private TextField txtSeuilCritique;
    @FXML private TextArea txtConclusion;
    @FXML private Label lblStatutValidation;
    @FXML private ListView<String> lvValidations;

    private Expert expertCourant;

    @FXML
    public void initialize() {
        cbHeureAnalyse.setItems(FXCollections.observableArrayList("08:00", "10:00", "14:00", "16:00"));
        cbHeureAnalyse.getSelectionModel().select("10:00");
        dpDateAnalyse.setValue(LocalDate.now());

        lvEchantillons.setItems(FXCollections.observableArrayList(
                "LAB-0248 · Eau inhabituelle — Oued Gabès (Résultats reçus)",
                "LAB-0247 · Air ambiant — Chott Essalem (En cours)",
                "LAB-0246 · Sol & Irrigation — Oasis Chenini (Reçu)"));

        Utilisateur u = GestionnaireAcces.getUtilisateurConnecte();
        if (u instanceof Expert) {
            setExpert((Expert) u);
        } else {
            Expert demo = new Expert(
                    "EXP-01", "Mansour", "Nabil", "nabil.mansour@gabes-respire.tn",
                    "expert123", "+216 55 333 444", "Chimie environnementale & Hydrologie");
            setExpert(demo);
        }
    }

    public void setExpert(Expert expert) {
        this.expertCourant = expert;
        lblExpertNom.setText("Expert : " + expert.getPrenom() + " " + expert.getNom());
        lblDomaine.setText("Domaine d'expertise : " + expert.getDomaineExpertise());
        rafraichirValidations();
    }

    private void rafraichirValidations() {
        lvValidations.setItems(FXCollections.observableArrayList(expertCourant.getResultatsValides()));
        lblNbValidations.setText(String.valueOf(expertCourant.getResultatsValides().size()));
    }

    private LocalDateTime lireCreneauSelectionne() {
        LocalDate date = dpDateAnalyse.getValue() != null ? dpDateAnalyse.getValue() : LocalDate.now();
        String heureStr = cbHeureAnalyse.getValue() != null ? cbHeureAnalyse.getValue() : "10:00";
        return LocalDateTime.of(date, LocalTime.parse(heureStr));
    }

    @FXML
    private void handleVerifierCreneau() {
        LocalDateTime creneau = lireCreneauSelectionne();
        boolean libre = expertCourant.estDisponible(creneau);
        if (libre) {
            lblDispoExpert.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0E6B50;");
            lblDispoExpert.setText("Expert disponible le " + creneau.toLocalDate() + " à " + creneau.toLocalTime() + ".");
        } else {
            lblDispoExpert.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #C53030;");
            lblDispoExpert.setText("Créneau déjà réservé le " + creneau.toLocalDate() + " à " + creneau.toLocalTime() + ".");
        }
    }

    @FXML
    private void handleReserverCreneau() {
        LocalDateTime creneau = lireCreneauSelectionne();
        if (expertCourant.estDisponible(creneau)) {
            expertCourant.reserverCreneau(creneau);
            lblDispoExpert.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0E6B50;");
            lblDispoExpert.setText("Créneau réservé avec succès pour le " + creneau.toLocalDate() + " à " + creneau.toLocalTime() + ".");
        } else {
            lblDispoExpert.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #C53030;");
            lblDispoExpert.setText("Impossible : ce créneau est déjà occupé.");
        }
    }

    @FXML
    private void handleEvaluerRisque() {
        try {
            String id = txtIdIncident.getText().trim();
            double mesure = Double.parseDouble(txtValeurMesuree.getText().trim());
            double seuil = Double.parseDouble(txtSeuilCritique.getText().trim());

            expertCourant.analyserIncident(id);
            String niveau = expertCourant.evaluerRisque(id, mesure, seuil);
            lblNiveauRisque.setText("NIVEAU : " + niveau);

            switch (niveau) {
                case "ALERTE":
                    lblNiveauRisque.setStyle("-fx-background-color: #FDE8E8; -fx-text-fill: #C53030; -fx-font-weight: bold; -fx-padding: 5 12 5 12; -fx-background-radius: 8;");
                    break;
                case "VIGILANCE":
                    lblNiveauRisque.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #B7791F; -fx-font-weight: bold; -fx-padding: 5 12 5 12; -fx-background-radius: 8;");
                    break;
                default:
                    lblNiveauRisque.setStyle("-fx-background-color: #E6F2EE; -fx-text-fill: #0E6B50; -fx-font-weight: bold; -fx-padding: 5 12 5 12; -fx-background-radius: 8;");
                    break;
            }
        } catch (NumberFormatException e) {
            lblNiveauRisque.setText("ERREUR DE SAISIE NUMÉRIQUE");
        }
    }

    @FXML
    private void handleValiderAnalyse() {
        String idAnalyse = txtIdIncident.getText().trim();
        String conclusion = txtConclusion.getText().trim();
        if (idAnalyse.isEmpty() || conclusion.isEmpty()) {
            lblStatutValidation.setText("Veuillez renseigner la référence et la conclusion.");
            return;
        }
        expertCourant.ajouterResultatAnalyse(idAnalyse, conclusion + " (" + lblNiveauRisque.getText() + ")");
        expertCourant.validerResultat(idAnalyse);
        rafraichirValidations();
        lblStatutValidation.setText("Analyse " + idAnalyse + " certifiée par " + expertCourant.getNom() + ".");
    }

    @FXML
    private void handleChangerEspace() {
        GestionnaireAcces.fermerSession();
        Stage stage = (Stage) lblExpertNom.getScene().getWindow();
        stage.close();
    }
}