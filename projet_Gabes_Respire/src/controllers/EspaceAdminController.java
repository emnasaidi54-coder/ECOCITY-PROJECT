package controllers;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Administrateur;
import models.AgentIntervenant;
import models.Expert;
import models.GestionnaireAcces;
import models.Incident;
import models.Utilisateur;
import services.Gestion_incidents_interventions;
import services.TacheDeDouis.NotificationService;

public class EspaceAdminController {

    private static final String STYLE_MENU_ACTIF =
            "-fx-background-color: #E8A838; -fx-text-fill: #1E2421; -fx-font-weight: bold; "
                    + "-fx-font-size: 13px; -fx-background-radius: 8; -fx-padding: 9 12 9 12; -fx-cursor: hand;";

    private static final String STYLE_MENU_INACTIF =
            "-fx-background-color: transparent; -fx-text-fill: #4A5550; "
                    + "-fx-font-size: 13px; -fx-background-radius: 8; -fx-padding: 9 12 9 12; -fx-cursor: hand;";

    @FXML private BorderPane borderPanePrincipal;
    @FXML private Button btnGestionUtilisateurs;
    @FXML private Button btnSignalements;
    @FXML private Button btnRolesPermissions;
    @FXML private Button btnCategories;
    @FXML private Button btnStatistiques;
    @FXML private Button btnArchives;
    @FXML private Button btnNotifications;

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
    private Node vueGestionUtilisateurs;
    private Button boutonCentreActif;

    private final ObservableList<UtilisateurRow> lignesTable = FXCollections.observableArrayList();
    private final Map<String, String> missionsActives = new HashMap<>();
    private final List<String> categoriesEnvironnementales = new ArrayList<>(Arrays.asList(
            "Pollution atmosphérique & Fumées industrielles",
            "Rejets liquides (Oued Gabès & Littoral)",
            "Déchets chimiques & Phosphogypse",
            "Nuisances olfactives & Émissions gazeuses",
            "Dégradation de l'oasis & Ressources hydriques"
    ));

    @FXML
    public void initialize() {
        if (borderPanePrincipal != null) {
            vueGestionUtilisateurs = borderPanePrincipal.getCenter();
        }
        boutonCentreActif = btnGestionUtilisateurs;
        activerBoutonMenu(btnGestionUtilisateurs);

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
                    "agent123", "+216 55 111 222", "Qualité de l'air & Contrôle industriel"));
            demo.ajouterUtilisateur(new AgentIntervenant(
                    "AG-02", "Haddad", "Karim", "karim.haddad@gabes-respire.tn",
                    "agent123", "+216 55 222 333", "Intervention terrain & Littoral"));
            demo.ajouterUtilisateur(new Expert(
                    "EXP-01", "Mansour", "Nabil", "nabil.mansour@gabes-respire.tn",
                    "expert123", "+216 55 333 444", "Eau & Chimie environnementale"));
            demo.ajouterUtilisateur(new Expert(
                    "EXP-02", "Karray", "Sonia", "sonia.karray@gabes-respire.tn",
                    "expert123", "+216 55 444 555", "Analyse atmosphérique & Toxicologie"));
            demo.ajouterUtilisateur(demo);

            missionsActives.put("AG-01", "Inspection terrain — Zone Ghannouch");
            missionsActives.put("EXP-01", "Évaluation laboratoire — Incident INC-01");

            setAdministrateur(demo);
        }
    }

    public void setAdministrateur(Administrateur admin) {
        this.adminCourant = admin;
        lblAdminNom.setText("Admin : " + admin.getPrenom() + " " + admin.getNom());
        rafraichirTableauEtStats();
        actualiserBadgeNotifications();
    }

    private void activerBoutonMenu(Button boutonActif) {
        Button[] boutons = {
                btnGestionUtilisateurs, btnSignalements, btnRolesPermissions,
                btnCategories, btnStatistiques, btnArchives, btnNotifications
        };
        for (Button b : boutons) {
            if (b != null) {
                b.setStyle(b == boutonActif ? STYLE_MENU_ACTIF : STYLE_MENU_INACTIF);
            }
        }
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

    // =========================================================================
    // NAVIGATION ENTRE LES ONGLETS DU MENU ADMIN
    // =========================================================================

    @FXML
    private void ouvrirGestionUtilisateurs() {
        rafraichirTableauEtStats();
        if (borderPanePrincipal != null && vueGestionUtilisateurs != null) {
            borderPanePrincipal.setCenter(vueGestionUtilisateurs);
        }
        boutonCentreActif = btnGestionUtilisateurs;
        activerBoutonMenu(btnGestionUtilisateurs);
    }

    @FXML
    private void ouvrirSignalements() {
        VBox conteneurGlobal = new VBox(14);
        conteneurGlobal.setStyle("-fx-background-color: #F7F3EA;");
        conteneurGlobal.setPadding(new Insets(18, 24, 18, 24));

        // Barre supérieure d'affectation d'un signalement à un agent intervenant
        VBox carteAssignation = new VBox(10);
        carteAssignation.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E5DEC9; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 16;");

        HBox entete = new HBox(10);
        entete.setAlignment(Pos.CENTER_LEFT);
        Label titre = new Label("Supervision des signalements & Affectation à un agent");
        titre.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E2421;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label badge = new Label("Transmission Admin → Agent");
        badge.setStyle("-fx-background-color: #FFF9EB; -fx-text-fill: #B7791F; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 10 4 10; -fx-background-radius: 6;");
        entete.getChildren().addAll(titre, spacer, badge);

        HBox barreAction = new HBox(10);
        barreAction.setAlignment(Pos.CENTER_LEFT);

        TextField txtIdSignalement = new TextField();
        txtIdSignalement.setPromptText("ID du signalement (ex: SG-0248)");
        txtIdSignalement.setPrefWidth(220);
        txtIdSignalement.setStyle("-fx-background-color: #FAF7F0; -fx-border-color: #D5CEB8; -fx-border-radius: 8; -fx-padding: 8;");

        TextField txtNoteMission = new TextField();
        txtNoteMission.setPromptText("Consigne ou zone d'intervention (optionnel)");
        txtNoteMission.setStyle("-fx-background-color: #FAF7F0; -fx-border-color: #D5CEB8; -fx-border-radius: 8; -fx-padding: 8;");
        HBox.setHgrow(txtNoteMission, Priority.ALWAYS);

        ComboBox<AgentIntervenant> cbAgents = new ComboBox<>();
        cbAgents.setPromptText("Choisir un agent actif");
        cbAgents.setPrefWidth(250);

        List<AgentIntervenant> agentsDisponibles = new ArrayList<>();
        for (Utilisateur u : adminCourant.getUtilisateursGeres()) {
            if (u instanceof AgentIntervenant) {
                agentsDisponibles.add((AgentIntervenant) u);
            }
        }
        cbAgents.setItems(FXCollections.observableArrayList(agentsDisponibles));
        cbAgents.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(AgentIntervenant item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getPrenom() + " " + item.getNom() + " (" + item.getId() + ")");
            }
        });
        cbAgents.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(AgentIntervenant item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getPrenom() + " " + item.getNom() + " (" + item.getId() + ")");
            }
        });
        if (!agentsDisponibles.isEmpty()) {
            cbAgents.getSelectionModel().selectFirst();
        }

        Label lblStatutEnvoi = new Label("");
        lblStatutEnvoi.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0E6B50;");

        Button btnEnvoyerAgent = new Button("Envoyer à l'agent");
        btnEnvoyerAgent.setStyle("-fx-background-color: #0E6B50; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 9 16 9 16; -fx-cursor: hand;");
        btnEnvoyerAgent.setOnAction(e -> {
            String idSig = txtIdSignalement.getText() == null ? "" : txtIdSignalement.getText().trim();
            AgentIntervenant agentChoisi = cbAgents.getValue();

            if (idSig.isEmpty()) {
                lblStatutEnvoi.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #C53030;");
                lblStatutEnvoi.setText("Veuillez saisir l'identifiant du signalement à transmettre.");
                return;
            }
            if (agentChoisi == null) {
                lblStatutEnvoi.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #C53030;");
                lblStatutEnvoi.setText("Aucun agent actif sélectionné.");
                return;
            }

            String consigne = (txtNoteMission.getText() == null || txtNoteMission.getText().isBlank())
                    ? "Traitement du signalement " + idSig
                    : "Signalement " + idSig + " — " + txtNoteMission.getText().trim();

            agentChoisi.mettreAJourStatut(idSig, "PLANIFIEE");
            missionsActives.put(agentChoisi.getId(), consigne);

            txtIdSignalement.clear();
            txtNoteMission.clear();

            lblStatutEnvoi.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0E6B50;");
            lblStatutEnvoi.setText("Signalement " + idSig + " transmis à "
                    + agentChoisi.getPrenom() + " " + agentChoisi.getNom()
                    + " (" + agentChoisi.getId() + ") · Statut : PLANIFIEE.");
        });

        barreAction.getChildren().addAll(txtIdSignalement, txtNoteMission, cbAgents, btnEnvoyerAgent);
        carteAssignation.getChildren().addAll(entete, barreAction, lblStatutEnvoi);
        conteneurGlobal.getChildren().add(carteAssignation);

        // Chargement de la liste complète des signalements en dessous
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ListeSignalementsView.fxml"));
            Parent vueListeSignalements = loader.load();
            ListeSignalementsController ctrl = loader.getController();
            ctrl.configurerUtilisateur(true, null);
            VBox.setVgrow(vueListeSignalements, Priority.ALWAYS);
            conteneurGlobal.getChildren().add(vueListeSignalements);
        } catch (IOException e) {
            Label erreur = new Label("Impossible de charger la liste des signalements : " + e.getMessage());
            erreur.setStyle("-fx-font-size: 13px; -fx-text-fill: #C53030;");
            conteneurGlobal.getChildren().add(erreur);
        }

        borderPanePrincipal.setCenter(conteneurGlobal);
        boutonCentreActif = btnSignalements;
        activerBoutonMenu(btnSignalements);
    }

    @FXML
    private void ouvrirRolesPermissions() {
        VBox contenu = creerConteneurPage(
                "Administration / Rôles & permissions",
                "Rôles & permissions",
                "Répartition des habilitations et contrôle d'accès par profil métier.");

        String[][] definitionsRoles = {
                {"CITOYEN", "Dépôt de signalements géolocalisés, suivi de ses dossiers et consultation des alertes publiques.", "#E6F2EE", "#0E6B50"},
                {"AGENT_INTERVENANT", "Vérification de recevabilité des signalements, planification et exécution des interventions terrain.", "#FFF9EB", "#B7791F"},
                {"EXPERT", "Saisie des prélèvements, analyses en laboratoire et évaluation scientifique du niveau de risque.", "#EBF4FF", "#2B6CB0"},
                {"ADMINISTRATEUR", "Gestion des comptes (activation/désactivation), transmission des signalements, supervision et archives.", "#FDE8E8", "#C53030"}
        };

        for (String[] def : definitionsRoles) {
            VBox carte = new VBox(8);
            carte.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E5DEC9; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 16;");

            HBox entete = new HBox(10);
            entete.setAlignment(Pos.CENTER_LEFT);

            Label badge = new Label(def[0]);
            badge.setStyle("-fx-background-color: " + def[2] + "; -fx-text-fill: " + def[3] + "; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 4 10 4 10; -fx-background-radius: 6;");

            List<String> membres = new ArrayList<>();
            for (Utilisateur u : adminCourant.getUtilisateursGeres()) {
                if (def[0].equalsIgnoreCase(adminCourant.gererRoles(u))) {
                    membres.add(u.getPrenom() + " " + u.getNom() + " (" + u.getId() + ")");
                }
            }
            Label compteur = new Label(membres.size() + " compte(s) actif(s)");
            compteur.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #4A5550;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            entete.getChildren().addAll(badge, spacer, compteur);

            Label desc = new Label(def[1]);
            desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #1E2421;");
            desc.setWrapText(true);

            Label listeMembres = new Label(membres.isEmpty()
                    ? "Comptes rattachés : gérés via l'inscription citoyenne."
                    : "Comptes rattachés : " + String.join("  ·  ", membres));
            listeMembres.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7570;");
            listeMembres.setWrapText(true);

            carte.getChildren().addAll(entete, desc, listeMembres);
            contenu.getChildren().add(carte);
        }

        borderPanePrincipal.setCenter(envelopperDansScrollPane(contenu));
        boutonCentreActif = btnRolesPermissions;
        activerBoutonMenu(btnRolesPermissions);
    }

    @FXML
    private void ouvrirCategories() {
        VBox contenu = creerConteneurPage(
                "Administration / Catégories",
                "Catégories de signalements",
                "Référentiel officiel des typologies d'incidents environnementaux à Gabès.");

        VBox carteAjout = new VBox(10);
        carteAjout.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E5DEC9; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 16;");

        Label lblTitreAjout = new Label("Ajouter une nouvelle catégorie");
        lblTitreAjout.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E2421;");

        HBox ligneAjout = new HBox(10);
        TextField txtNouvelleCategorie = new TextField();
        txtNouvelleCategorie.setPromptText("Ex : Pollution sonore industrielle, Fuite de gaz...");
        HBox.setHgrow(txtNouvelleCategorie, Priority.ALWAYS);

        Button btnAjouterCat = new Button("+ Ajouter");
        btnAjouterCat.setStyle("-fx-background-color: #0E6B50; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 16 8 16; -fx-cursor: hand;");
        btnAjouterCat.setOnAction(e -> {
            String val = txtNouvelleCategorie.getText() == null ? "" : txtNouvelleCategorie.getText().trim();
            if (!val.isEmpty() && !categoriesEnvironnementales.contains(val)) {
                categoriesEnvironnementales.add(val);
                ouvrirCategories();
            }
        });

        ligneAjout.getChildren().addAll(txtNouvelleCategorie, btnAjouterCat);
        carteAjout.getChildren().addAll(lblTitreAjout, ligneAjout);
        contenu.getChildren().add(carteAjout);

        VBox listeCarte = new VBox(10);
        listeCarte.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E5DEC9; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 16;");
        Label lblListe = new Label("Catégories actives (" + categoriesEnvironnementales.size() + ")");
        lblListe.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E2421;");
        listeCarte.getChildren().add(lblListe);

        for (int i = 0; i < categoriesEnvironnementales.size(); i++) {
            final int index = i;
            String cat = categoriesEnvironnementales.get(i);

            HBox ligne = new HBox(12);
            ligne.setAlignment(Pos.CENTER_LEFT);
            ligne.setStyle("-fx-background-color: #FAF7F0; -fx-border-color: #E5DEC9; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 14 10 14;");

            Label code = new Label("CAT-0" + (i + 1));
            code.setStyle("-fx-background-color: #E6F2EE; -fx-text-fill: #0E6B50; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 8 3 8; -fx-background-radius: 6;");

            Label nomCat = new Label(cat);
            nomCat.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1E2421;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button btnSuppr = new Button("Retirer");
            btnSuppr.setStyle("-fx-background-color: #FDE8E8; -fx-text-fill: #C53030; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 5 10 5 10; -fx-cursor: hand;");
            btnSuppr.setOnAction(e -> {
                categoriesEnvironnementales.remove(index);
                ouvrirCategories();
            });

            ligne.getChildren().addAll(code, nomCat, spacer, btnSuppr);
            listeCarte.getChildren().add(ligne);
        }

        contenu.getChildren().add(listeCarte);
        borderPanePrincipal.setCenter(envelopperDansScrollPane(contenu));
        boutonCentreActif = btnCategories;
        activerBoutonMenu(btnCategories);
    }

    @FXML
    private void ouvrirStatistiques() {
        VBox contenu = creerConteneurPage(
                "Administration / Statistiques & Supervision",
                "Statistiques de la plateforme",
                "Vue globale des utilisateurs, de la disponibilité des agents et des missions d'expertise.");

        int actifs = adminCourant.getNombreUtilisateursActifs();
        int inactifs = adminCourant.getNombreUtilisateursInactifs();
        int totalUtilisateurs = actifs + inactifs;

        List<AgentIntervenant> agentsEnMission = new ArrayList<>();
        List<AgentIntervenant> agentsDisponibles = new ArrayList<>();
        int totalAgents = 0;

        List<Expert> expertsEnMission = new ArrayList<>();
        List<Expert> expertsDisponibles = new ArrayList<>();
        int totalExperts = 0;

        for (Utilisateur u : adminCourant.getUtilisateursGeres()) {
            if (u instanceof AgentIntervenant) {
                totalAgents++;
                AgentIntervenant ag = (AgentIntervenant) u;
                if (estAgentEnMission(ag)) {
                    agentsEnMission.add(ag);
                } else {
                    agentsDisponibles.add(ag);
                }
            } else if (u instanceof Expert) {
                totalExperts++;
                Expert exp = (Expert) u;
                if (estExpertEnMission(exp)) {
                    expertsEnMission.add(exp);
                } else {
                    expertsDisponibles.add(exp);
                }
            }
        }

        for (Utilisateur u : adminCourant.getUtilisateursDesactives()) {
            if (u instanceof AgentIntervenant) {
                totalAgents++;
            } else if (u instanceof Expert) {
                totalExperts++;
            }
        }

        HBox kpiUtilisateurs = new HBox(14);
        kpiUtilisateurs.getChildren().addAll(
                creerCarteKpi(String.valueOf(totalUtilisateurs), "Utilisateurs total", "#FFFFFF", "#E5DEC9", "#1E2421", "#5E6863"),
                creerCarteKpi(String.valueOf(actifs), "Utilisateurs actifs", "#EAF6F2", "#BFE3D7", "#0E6B50", "#0E6B50"),
                creerCarteKpi(String.valueOf(inactifs), "Utilisateurs inactifs", "#FFF5F5", "#FEB2B2", "#C53030", "#9B2C2C")
        );
        contenu.getChildren().add(kpiUtilisateurs);

        HBox kpiEquipes = new HBox(14);
        kpiEquipes.getChildren().addAll(
                creerCarteKpi(
                        totalAgents + " (" + agentsEnMission.size() + " en mission / " + agentsDisponibles.size() + " dispo)",
                        "Agents intervenants",
                        "#FFF9EB", "#F3DFB1", "#B7791F", "#744210"),
                creerCarteKpi(
                        totalExperts + " (" + expertsEnMission.size() + " en mission / " + expertsDisponibles.size() + " dispo)",
                        "Experts scientifiques",
                        "#EBF4FF", "#BEE3F8", "#2B6CB0", "#2C5282")
        );
        contenu.getChildren().add(kpiEquipes);

        VBox blocAgents = new VBox(12);
        blocAgents.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E5DEC9; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 18;");
        Label titreAgents = new Label("Agents intervenants (" + totalAgents + " au total · "
                + agentsEnMission.size() + " en mission · " + agentsDisponibles.size() + " non en mission)");
        titreAgents.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E2421;");
        blocAgents.getChildren().add(titreAgents);

        if (agentsEnMission.isEmpty() && agentsDisponibles.isEmpty()) {
            Label vide = new Label("Aucun agent actif enregistré.");
            vide.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7570;");
            blocAgents.getChildren().add(vide);
        } else {
            for (AgentIntervenant ag : agentsEnMission) {
                String detailMission = missionsActives.getOrDefault(ag.getId(),
                        ag.getInterventions().size() + " intervention(s) assignée(s)");
                blocAgents.getChildren().add(creerLigneMissionActeur(
                        ag.getId(), ag.getPrenom() + " " + ag.getNom(),
                        "Spécialité : " + ag.getSpecialite(),
                        true, detailMission));
            }
            for (AgentIntervenant ag : agentsDisponibles) {
                blocAgents.getChildren().add(creerLigneMissionActeur(
                        ag.getId(), ag.getPrenom() + " " + ag.getNom(),
                        "Spécialité : " + ag.getSpecialite(),
                        false, "Disponible pour une nouvelle intervention"));
            }
        }
        contenu.getChildren().add(blocAgents);

        VBox blocExperts = new VBox(12);
        blocExperts.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E5DEC9; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 18;");
        Label titreExperts = new Label("Experts scientifiques (" + totalExperts + " au total · "
                + expertsEnMission.size() + " en mission · " + expertsDisponibles.size() + " non en mission)");
        titreExperts.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E2421;");
        blocExperts.getChildren().add(titreExperts);

        if (expertsEnMission.isEmpty() && expertsDisponibles.isEmpty()) {
            Label vide = new Label("Aucun expert actif enregistré.");
            vide.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7570;");
            blocExperts.getChildren().add(vide);
        } else {
            Label sousTitreEnMission = new Label("Experts actuellement en mission (" + expertsEnMission.size() + ") :");
            sousTitreEnMission.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #B7791F;");
            blocExperts.getChildren().add(sousTitreEnMission);

            if (expertsEnMission.isEmpty()) {
                Label aucun = new Label("Aucun expert n'est actuellement en mission.");
                aucun.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7570;");
                blocExperts.getChildren().add(aucun);
            } else {
                for (Expert exp : expertsEnMission) {
                    String detailMission = missionsActives.getOrDefault(exp.getId(), "Analyse & évaluation de risque en cours");
                    blocExperts.getChildren().add(creerLigneMissionActeur(
                            exp.getId(), exp.getPrenom() + " " + exp.getNom(),
                            "Domaine : " + exp.getDomaineExpertise(),
                            true, detailMission));
                }
            }

            Label sousTitreDispo = new Label("Experts non en mission / disponibles (" + expertsDisponibles.size() + ") :");
            sousTitreDispo.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0E6B50; -fx-padding: 6 0 0 0;");
            blocExperts.getChildren().add(sousTitreDispo);

            if (expertsDisponibles.isEmpty()) {
                Label aucun = new Label("Tous les experts actifs sont actuellement mobilisés en mission.");
                aucun.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7570;");
                blocExperts.getChildren().add(aucun);
            } else {
                for (Expert exp : expertsDisponibles) {
                    blocExperts.getChildren().add(creerLigneMissionActeur(
                            exp.getId(), exp.getPrenom() + " " + exp.getNom(),
                            "Domaine : " + exp.getDomaineExpertise(),
                            false, "Disponible pour une nouvelle expertise"));
                }
            }
        }
        contenu.getChildren().add(blocExperts);

        borderPanePrincipal.setCenter(envelopperDansScrollPane(contenu));
        boutonCentreActif = btnStatistiques;
        activerBoutonMenu(btnStatistiques);
    }

    @FXML
    private void ouvrirArchives() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/archives.fxml"));
            Parent vueArchives = loader.load();
            borderPanePrincipal.setCenter(vueArchives);
        } catch (Exception e) {
            VBox fallback = creerConteneurPage(
                    "Administration / Archives",
                    "Archives des dossiers clôturés",
                    "Consultation des signalements et interventions archivés.");
            Label erreur = new Label("Impossible de charger la vue archives : " + e.getMessage());
            erreur.setStyle("-fx-font-size: 13px; -fx-text-fill: #C53030;");
            fallback.getChildren().add(erreur);
            borderPanePrincipal.setCenter(envelopperDansScrollPane(fallback));
        }
        boutonCentreActif = btnArchives;
        activerBoutonMenu(btnArchives);
    }

    // =========================================================================
    // OUTILS DE CONSTRUCTION DES VUES STATISTIQUES & MISSIONS
    // =========================================================================

    private boolean estAgentEnMission(AgentIntervenant agent) {
        return missionsActives.containsKey(agent.getId())
                || !agent.getInterventions().isEmpty()
                || !agent.estDisponible(LocalDateTime.now(), null);
    }

    private boolean estExpertEnMission(Expert expert) {
        if (missionsActives.containsKey(expert.getId())) {
            return true;
        }
        Utilisateur connecte = GestionnaireAcces.getUtilisateurConnecte();
        if (connecte != null && expert.getId().equals(connecte.getId())) {
            Gestion_incidents_interventions serviceIncidents = IncidentController.getService();
            List<Incident> incidents = serviceIncidents.getIncidents();
            return incidents != null && !incidents.isEmpty();
        }
        return false;
    }

    private HBox creerLigneMissionActeur(String idUtilisateur, String nomComplet, String sousInfo, boolean enMission, String libelleMission) {
        HBox ligne = new HBox(12);
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.setStyle("-fx-background-color: #FAF7F0; -fx-border-color: #E5DEC9; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 14 12 14;");

        VBox infos = new VBox(3);
        Label lblNom = new Label(nomComplet + " (" + idUtilisateur + ")");
        lblNom.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1E2421;");

        Label lblSub = new Label(sousInfo + "  ·  " + libelleMission);
        lblSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #5E6863;");
        infos.getChildren().addAll(lblNom, lblSub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badgeEtat = new Label(enMission ? "EN MISSION" : "NON EN MISSION");
        badgeEtat.setStyle(enMission
                ? "-fx-background-color: #FFF9EB; -fx-border-color: #F3DFB1; -fx-text-fill: #B7791F; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 10 4 10; -fx-background-radius: 6; -fx-border-radius: 6;"
                : "-fx-background-color: #EAF6F2; -fx-border-color: #BFE3D7; -fx-text-fill: #0E6B50; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 10 4 10; -fx-background-radius: 6; -fx-border-radius: 6;");

        Button btnActionMission = new Button(enMission ? "Libérer" : "Affecter mission");
        btnActionMission.setStyle(enMission
                ? "-fx-background-color: #FFFFFF; -fx-border-color: #D5CEB8; -fx-text-fill: #1E2421; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-border-radius: 6; -fx-padding: 5 10 5 10; -fx-cursor: hand;"
                : "-fx-background-color: #0E6B50; -fx-text-fill: #FFFFFF; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 5 10 5 10; -fx-cursor: hand;");
        btnActionMission.setOnAction(e -> {
            if (enMission) {
                missionsActives.remove(idUtilisateur);
            } else {
                missionsActives.put(idUtilisateur, "Mission assignée par l'administrateur");
            }
            ouvrirStatistiques();
        });

        ligne.getChildren().addAll(infos, spacer, badgeEtat, btnActionMission);
        return ligne;
    }

    private VBox creerCarteKpi(String valeur, String libelle, String bg, String border, String valColor, String lblColor) {
        VBox carte = new VBox(4);
        carte.setStyle("-fx-background-color: " + bg + "; -fx-border-color: " + border + "; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 15;");
        HBox.setHgrow(carte, Priority.ALWAYS);

        Label lblVal = new Label(valeur);
        lblVal.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + valColor + ";");

        Label lblTitre = new Label(libelle);
        lblTitre.setStyle("-fx-font-size: 12px; -fx-text-fill: " + lblColor + ";");

        carte.getChildren().addAll(lblVal, lblTitre);
        return carte;
    }

    private VBox creerConteneurPage(String filAriane, String titre, String sousTitre) {
        VBox contenu = new VBox(18);
        contenu.setStyle("-fx-background-color: #F7F3EA;");
        contenu.setPadding(new Insets(20, 28, 26, 28));

        HBox barreHaut = new HBox();
        barreHaut.setAlignment(Pos.CENTER_LEFT);
        Label lblChemin = new Label(filAriane);
        lblChemin.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7570;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label badgeAdmin = new Label(lblAdminNom != null ? lblAdminNom.getText() : "Administrateur habilité");
        badgeAdmin.setStyle("-fx-background-color: #E6F2EE; -fx-text-fill: #0E6B50; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 6 12 6 12; -fx-background-radius: 14;");
        barreHaut.getChildren().addAll(lblChemin, spacer, badgeAdmin);

        VBox blocTitre = new VBox(4);
        Label lblTitre = new Label(titre);
        lblTitre.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #1E2421;");
        Label lblSousTitre = new Label(sousTitre);
        lblSousTitre.setStyle("-fx-font-size: 13px; -fx-text-fill: #5E6863;");
        blocTitre.getChildren().addAll(lblTitre, lblSousTitre);

        contenu.getChildren().addAll(barreHaut, blocTitre);
        return contenu;
    }

    private ScrollPane envelopperDansScrollPane(Node contenu) {
        ScrollPane scroll = new ScrollPane(contenu);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #F7F3EA; -fx-background-color: #F7F3EA;");
        return scroll;
    }

    // =========================================================================
    // ACTIONS GESTION DES UTILISATEURS & NOTIFICATIONS
    // =========================================================================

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

        // refuse un email déjà utilisé et ajoute le compte à la liste de connexion
        if (!ConnexionController.getInstance().ajouterCompteProfessionnel(nouveau)) {
            lblMessageAdmin.setText("Cet email est déjà utilisé.");
            return;
        }
        adminCourant.ajouterUtilisateur(nouveau);

        txtNom.clear();
        txtPrenom.clear();
        txtEmail.clear();
        txtTelephone.clear();
        rafraichirTableauEtStats();
        lblMessageAdmin.setText("Compte " + id + " (" + role + ") créé · connexion : " + email + " / pass123");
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
    private void ouvrirNotifications() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/notifications.fxml"));
            Parent root = loader.load();

            NotificationController ctrl = loader.getController();
            String idActeur = (adminCourant != null && adminCourant.getId() != null)
                    ? adminCourant.getId()
                    : "ADM-01";
            ctrl.setIdUtilisateur(idActeur);

            activerBoutonMenu(btnNotifications);

            Stage stage = new Stage();
            stage.setTitle("Gabès Respire — Mes notifications (Administrateur)");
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
        if (btnNotifications != null && adminCourant != null && adminCourant.getId() != null) {
            int nonLues = NotificationService.getInstance().compterNonLues(adminCourant.getId());
            btnNotifications.setText(nonLues > 0 ? "Notifications (" + nonLues + ")" : "Notifications");
        }
    }

    @FXML
    private void handleChangerEspace() {
        GestionnaireAcces.fermerSession();
        Stage stage = (Stage) lblAdminNom.getScene().getWindow();
        ConnexionController.getInstance().afficher(stage);
    }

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