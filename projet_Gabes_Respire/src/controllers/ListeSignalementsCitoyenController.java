package controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import models.*;
import services.GestionnaireSignalement;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ListeSignalementsCitoyenController {

    @FXML private Label lblSousTitre;
    @FXML private Label lblTitrePage;

    // Composants de recherche et filtres reliés au FXML
    @FXML private TextField txtRecherche;
    @FXML private ComboBox<String> comboFiltreType;
    @FXML private ComboBox<String> comboFiltreStatut;
    @FXML private DatePicker dpFiltreDate;
    private final DateTimeFormatter formatDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    @FXML private Button btnReinitialiserFiltres;
    @FXML private Button btnNouveauSignalement;
    @FXML private Label lblCompteur;

    // Tableau et colonnes reliés au FXML
    @FXML private TableView<Signalement> tableSignalements;
    @FXML private TableColumn<Signalement, String> colId;
    @FXML private TableColumn<Signalement, String> colType;
    @FXML private TableColumn<Signalement, String> colLieu;
    @FXML private TableColumn<Signalement, String> colDescription;
    @FXML private TableColumn<Signalement, String> colDate;
    @FXML private TableColumn<Signalement, String> colStatut;

    //bouton barre left
    @FXML private Button menuAccueil;
    @FXML private Button menuNotifications;
    @FXML private Button menuProfil;
    @FXML private Button boutonDeconnexion;

    // Boutons d'action en bas du tableau
    @FXML private Button btnVoirSuivi;

    // Liste principale contenant tous les signalements
    private final ObservableList<Signalement> donneesSignalements = FXCollections.observableArrayList();
    // Liste filtrée dynamiquement selon la recherche et les ComboBox
    private FilteredList<Signalement> listeFiltree;
    private final GestionnaireSignalement gestionnaire = GestionnaireSignalement.getInstance();
    // Définit si l'utilisateur connecté a les droits Admin/Agent (false = Citoyen par défaut)
    private boolean modeAdmin = false;

    private Stage stage;
    private ConnexionController connexionController;
    private Citoyen citoyen;

    public ListeSignalementsCitoyenController(
            Stage stage,
            ConnexionController connexionController,
            Citoyen citoyen) {

        this.stage = stage;
        this.connexionController = connexionController;
        this.citoyen = citoyen;
    }

    public void afficher() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/ListeSignalementsCitoyenView.fxml")
            );

            loader.setController(this);

            Parent root = loader.load();

            stage.setTitle("Gabès Respire - Mes signalements");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Impossible d'ouvrir la liste des signalements.");
            alert.showAndWait();
        }
    }

    public void setModeAdmin(boolean modeAdmin) {// Permet aux espaces Citoyen/Admin de configurer le rôle actif
        this.modeAdmin = modeAdmin;
        appliquerDroitsAcces();
    }

    private void appliquerDroitsAcces() {// Adapte les composants visibles et les titres selon le profil connecté
        //on supprime le btn nouveau signalement si c'est un admin
        if (btnNouveauSignalement != null) {
            btnNouveauSignalement.setVisible(!modeAdmin);
            btnNouveauSignalement.setManaged(!modeAdmin);
        }
        //titre d page adapté au mode
        if (lblSousTitre != null) {
            lblSousTitre.setText(modeAdmin ? "GABÈS RESPIRE / ESPACE ADMINISTRATION" : "GABÈS RESPIRE / ESPACE CITOYEN");
        }
        if (lblTitrePage != null) {
            lblTitrePage.setText(modeAdmin ? "Gestion des signalements" : "Mes signalements");
        }
    }


    @FXML
    public void initialize() {
        // Associe chaque colonne du TableView à la propriété correspondante
        colId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getIdSignalement()));
        colType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategorie()));
        colLieu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLocalisation()));
        colDescription.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));
        colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDateSignalement().format(formatDate)));
        colStatut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatut().name()));
        dpFiltreDate.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        btnNouveauSignalement.setVisible(!modeAdmin);
        btnNouveauSignalement.setManaged(!modeAdmin);
        // Remplit les listes déroulantes de filtres
        comboFiltreType.getItems().addAll(
                "Toutes les catégories",
                "Pollution de l'air",
                "Pollution marine",
                "Sécurité alimentaire"
        );
        comboFiltreType.setValue("Toutes les catégories");

        comboFiltreStatut.getItems().addAll(
                "Tous les statuts",
                "NOUVEAU",
                "EN_COURS",
                "TRAITE",
                "REJETE"
        );
        comboFiltreStatut.setValue("Tous les statuts");

        chargerDonneesDemo();

        //
        // Configure le filtrage en temps réel
        listeFiltree = new FilteredList<>(donneesSignalements, p -> true);
        tableSignalements.setItems(listeFiltree);
        mettreAJourCompteur();

        // Écouteurs : chaque frappe clavier ou changement de filtre met à jour le tableau
        txtRecherche.textProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        comboFiltreType.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        comboFiltreStatut.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());

        // Actions des boutons
        btnReinitialiserFiltres.setOnAction(e -> reinitialiserFiltres());
        btnNouveauSignalement.setOnAction(e -> ouvrirFenetreDepot());
        btnVoirSuivi.setOnAction(e -> afficherSelection("Suivi de traitement"));

        // menu et boutons
        menuAccueil.setOnAction(e -> new EspaceCitoyenController(stage, connexionController, citoyen).afficher());
        menuProfil.setOnAction(e -> new ProfilController(stage, connexionController, citoyen).afficher());
        menuNotifications.setOnAction(e -> onNotifications());
        boutonDeconnexion.setOnAction(e -> {
            citoyen.seDeconnecter();
            connexionController.afficher(stage);
        });
        appliquerDroitsAcces();//appliquer les droits après le chargement des composants FXML
    }


    // Ajoute 3 signalements réalistes de Gabès pour tester l'interface
    private void chargerDonneesDemo() {
        if (gestionnaire.getSignalements().isEmpty()) {
            Signalement s1 = new SignalementAir("SIG-001", "Fumée dense et odeur soufrée près de la zone industrielle.", "Chott Essalem", "Zone industrielle", LocalDateTime.of(2026, 12, 10, 9, 30), LocalDateTime.of(2026, 12, 10, 9, 0), "Fumée dense");
            s1.setStatut(StatutSignalement.EN_COURS);
            Signalement s2 = new SignalementMarin("SIG-002", "Rejets liquides inhabituels observés sur le littoral.", "Plage de Gabès","Zone industrielle", LocalDateTime.of(2026, 12, 11, 14, 15), LocalDateTime.of(2026, 12, 11, 14, 0), "Plage Nord");
            Signalement s3 = new SignalementSecuriteAlimentaire("SIG-003", "Produits de la mer exposés sans chaîne du froid.", "Marché Central","Zone industrielle", LocalDateTime.of(2026, 12, 12, 11, 0), LocalDateTime.of(2026, 12, 12, 10, 45), "Poissons frais");
            s3.setStatut(StatutSignalement.TRAITE);

            gestionnaire.ajouterSignalement(s1);
            gestionnaire.ajouterSignalement(s2);
            gestionnaire.ajouterSignalement(s3);
        }
        donneesSignalements.setAll(gestionnaire.getSignalements());
    }



    // Applique simultanément la recherche texte, le filtre catégorie et le filtre statut
    private void appliquerFiltres() {
        String recherche = txtRecherche.getText() == null ? "" : txtRecherche.getText().toLowerCase().trim();
        String typeChoisi = comboFiltreType.getValue();
        String statutChoisi = comboFiltreStatut.getValue();
        LocalDate dateChoisie = dpFiltreDate.getValue();
        String dateFormatee = (dateChoisie != null) ? dateChoisie.format(formatDate) : "";

        listeFiltree.setPredicate(sig -> {
            boolean matchTexte = recherche.isEmpty()
                    || sig.getLocalisation().toLowerCase().contains(recherche)
                    || sig.getDescription().toLowerCase().contains(recherche)
                    || sig.getIdSignalement().toLowerCase().contains(recherche);

            boolean matchType = typeChoisi == null || typeChoisi.equals("Toutes les catégories")
                    || sig.getCategorie().equals(typeChoisi);

            boolean matchStatut = statutChoisi == null || statutChoisi.equals("Tous les statuts")
                    || sig.getStatut().name().equals(statutChoisi);

            boolean matchDate = dateFormatee.isEmpty()
                    || sig.getDateSignalement().format(formatDate) .equals(dateFormatee);

            return matchTexte && matchType && matchStatut && matchDate;
        });

        mettreAJourCompteur();
    }

    // Met à jour le label affichant le nombre de résultats trouvés
    private void mettreAJourCompteur() {
        lblCompteur.setText(listeFiltree.size() + " signalement(s) affiché(s)");
    }

    // Remet tous les filtres à zéro
    private void reinitialiserFiltres() {
        txtRecherche.clear();
        comboFiltreType.setValue("Toutes les catégories");
        comboFiltreStatut.setValue("Tous les statuts");
        dpFiltreDate.setValue(null);
    }

    // Ouvre l'écran (DepotSignalementView.fxml) en cliquant sur "+ Nouveau signalement"
    private void ouvrirFenetreDepot() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/DepotSignalementView.fxml"));
            Parent root = loader.load();
            SignalementController ctrl = loader.getController();
            ctrl.setOnSignalementAjoute(() -> {
                donneesSignalements.setAll(gestionnaire.getSignalements());
                appliquerFiltres();
            });
            Stage stage = new Stage();
            stage.setTitle("Gabès Respire - Nouveau signalement");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Vérifie qu'une ligne est sélectionnée avant d'ouvrir le détail ou le suivi
    // Ouvre l'écran de détail & suivi en transmettant les droits d'accès (modeAdmin)
    private void afficherSelection(String titreAction) {
        Signalement selection = tableSignalements.getSelectionModel().getSelectedItem();
        if (selection == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune sélection");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner un signalement dans le tableau.");
            alert.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/DetailSignalementView.fxml"));
            Parent root = loader.load();

            DetailSignalementController ctrl = loader.getController();
            ctrl.setSignalement(selection, modeAdmin, () -> {
                tableSignalements.refresh();
                appliquerFiltres();
            });

            Stage stage = new Stage();
            stage.setTitle("Gabès Respire - " + titreAction + " (" + selection.getIdSignalement() + ")");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onNotifications() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/notifications.fxml")
            );

            Parent racine = loader.load();

            // Récupération du contrôleur des notifications
            NotificationController nc = loader.getController();

            // Transmission de l'identifiant du citoyen connecté
            nc.setIdUtilisateur(citoyen.getId());

            Stage fenetre = new Stage();
            fenetre.initOwner(stage);
            fenetre.setTitle("Gabès Respire - Notifications");
            fenetre.setScene(new Scene(racine, 900, 650));
            fenetre.show();

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText(
                    "Impossible d'ouvrir les notifications."
            );
            alert.showAndWait();
            e.printStackTrace();
        }

    }
}
