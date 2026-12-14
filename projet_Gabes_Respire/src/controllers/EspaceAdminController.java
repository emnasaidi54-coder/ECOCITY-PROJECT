package controllers;

import java.util.UUID;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import models.Administrateur;
import models.AgentIntervenant;
import models.Expert;
import models.GestionnaireAcces;
import models.Utilisateur;

public class EspaceAdminController {

    @FXML private Label lblAdminNom;
    @FXML private Label lblTotalComptes;
    @FXML private Label lblComptesActifs;
    @FXML private Label lblComptesInactifs;
    @FXML private Label lblResumeStats;
    @FXML private Label lblMessageAdmin;

    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelephone;
    @FXML private ComboBox<String> cbRole;

    @FXML private TableView<UtilisateurRow> tableUtilisateurs;
    @FXML private TableColumn<UtilisateurRow, String> colId;
    @FXML private TableColumn<UtilisateurRow, String> colNomComplet;
    @FXML private TableColumn<UtilisateurRow, String> colEmail;
    @FXML private TableColumn<UtilisateurRow, String> colRole;
    @FXML private TableColumn<UtilisateurRow, String> colStatut;

    private Administrateur adminCourant;
    private final ObservableList<UtilisateurRow> lignesTable = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbRole.setItems(FXCollections.observableArrayList("AGENT_INTERVENANT", "EXPERT", "ADMINISTRATEUR"));
        cbRole.getSelectionModel().select("AGENT_INTERVENANT");

        colId.setCellValueFactory(data -> data.getValue().idProperty());
        colNomComplet.setCellValueFactory(data -> data.getValue().nomCompletProperty());
        colEmail.setCellValueFactory(data -> data.getValue().emailProperty());
        colRole.setCellValueFactory(data -> data.getValue().roleProperty());
        colStatut.setCellValueFactory(data -> data.getValue().statutProperty());
        tableUtilisateurs.setItems(lignesTable);

        Utilisateur u = GestionnaireAcces.getUtilisateurConnecte();
        if (u instanceof Administrateur) {
            setAdministrateur((Administrateur) u);
        } else {
            Administrateur demo = new Administrateur(
                    "ADM-01", "Ben Youssef", "Leila", "leila.admin@gabes-respire.tn",
                    "admin123", "+216 55 999 000", "SUPER_ADMIN");
            demo.ajouterUtilisateur(new AgentIntervenant(
                    "AG-01", "Trabelsi", "Salma", "salma.trabelsi@gabes-respire.tn",
                    "agent123", "+216 55 111 222", "Secteur Gabès"));
            demo.ajouterUtilisateur(new Expert(
                    "EXP-01", "Mansour", "Nabil", "nabil.mansour@gabes-respire.tn",
                    "expert123", "+216 55 333 444", "Laboratoire Eau"));
            demo.ajouterUtilisateur(demo);
            setAdministrateur(demo);
        }
    }

    public void setAdministrateur(Administrateur admin) {
        this.adminCourant = admin;
        lblAdminNom.setText("Admin : " + admin.getPrenom() + " " + admin.getNom());
        rafraichirTableauEtStats();
    }

    private void rafraichirTableauEtStats() {
        lignesTable.clear();

        for (Utilisateur u : adminCourant.getUtilisateursGeres()) {
            lignesTable.add(new UtilisateurRow(
                    u.getId(),
                    u.getPrenom() + " " + u.getNom(),
                    u.getEmail(),
                    adminCourant.gererRoles(u),
                    "Actif"));
        }

        for (Utilisateur u : adminCourant.getUtilisateursDesactives()) {
            lignesTable.add(new UtilisateurRow(
                    u.getId(),
                    u.getPrenom() + " " + u.getNom(),
                    u.getEmail(),
                    adminCourant.gererRoles(u),
                    "Désactivé"));
        }

        int actifs = adminCourant.getNombreUtilisateursActifs();
        int inactifs = adminCourant.getNombreUtilisateursInactifs();
        lblTotalComptes.setText(String.valueOf(actifs + inactifs));
        lblComptesActifs.setText(String.valueOf(actifs));
        lblComptesInactifs.setText(String.valueOf(inactifs));
        lblResumeStats.setText(adminCourant.consulterStatistiques());
    }

    @FXML
    private void handleAjouterUtilisateur() {
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String email = txtEmail.getText().trim();
        String tel = txtTelephone.getText().trim();
        String role = cbRole.getValue();

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
            lblMessageAdmin.setText("Veuillez remplir nom, prénom et email.");
            return;
        }

        String id = "USR-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        Utilisateur nouveau;
        if ("EXPERT".equals(role)) {
            nouveau = new Expert(id, nom, prenom, email, "pass123", tel, "Analyse environnementale");
        } else if ("ADMINISTRATEUR".equals(role)) {
            nouveau = new Administrateur(id, nom, prenom, email, "pass123", tel, "ADMIN_LOCAL");
        } else {
            nouveau = new AgentIntervenant(id, nom, prenom, email, "pass123", tel, "Intervention terrain");
        }

        adminCourant.ajouterUtilisateur(nouveau);
        txtNom.clear();
        txtPrenom.clear();
        txtEmail.clear();
        txtTelephone.clear();
        rafraichirTableauEtStats();
        lblMessageAdmin.setText("Compte " + id + " (" + role + ") ajouté aux utilisateurs actifs.");
    }

    @FXML
    private void handleDesactiverUtilisateur() {
        UtilisateurRow selection = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selection == null) {
            lblMessageAdmin.setText("Sélectionnez d'abord un utilisateur dans le tableau.");
            return;
        }
        boolean ok = adminCourant.desactiverUtilisateur(selection.getId());
        rafraichirTableauEtStats();
        lblMessageAdmin.setText(ok
                ? "Compte " + selection.getId() + " désactivé (conservé dans les comptes inactifs)."
                : "Ce compte est déjà désactivé.");
    }

    @FXML
    private void handleReactiverUtilisateur() {
        UtilisateurRow selection = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selection == null) {
            lblMessageAdmin.setText("Sélectionnez d'abord un compte désactivé dans le tableau.");
            return;
        }
        boolean ok = adminCourant.reactiverUtilisateur(selection.getId());
        rafraichirTableauEtStats();
        lblMessageAdmin.setText(ok
                ? "Compte " + selection.getId() + " réactivé et réintégré aux utilisateurs gérés."
                : "Ce compte est déjà actif.");
    }

    @FXML
    private void handleChangerEspace() {
        GestionnaireAcces.fermerSession();
        Stage stage = (Stage) lblAdminNom.getScene().getWindow();
        stage.close();
    }

    // Classe interne pour alimenter proprement le TableView JavaFX
    public static class UtilisateurRow {
        private final SimpleStringProperty id;
        private final SimpleStringProperty nomComplet;
        private final SimpleStringProperty email;
        private final SimpleStringProperty role;
        private final SimpleStringProperty statut;

        public UtilisateurRow(String id, String nomComplet, String email, String role, String statut) {
            this.id = new SimpleStringProperty(id);
            this.nomComplet = new SimpleStringProperty(nomComplet);
            this.email = new SimpleStringProperty(email);
            this.role = new SimpleStringProperty(role);
            this.statut = new SimpleStringProperty(statut);
        }

        public String getId() { return id.get(); }
        public SimpleStringProperty idProperty() { return id; }
        public SimpleStringProperty nomCompletProperty() { return nomComplet; }
        public SimpleStringProperty emailProperty() { return email; }
        public SimpleStringProperty roleProperty() { return role; }
        public SimpleStringProperty statutProperty() { return statut; }
    }
}