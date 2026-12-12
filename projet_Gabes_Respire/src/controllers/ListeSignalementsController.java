package controllers;

import javafx.scene.control.DatePicker;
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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ListeSignalementsController {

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
    @FXML private TableView<SignalementRow> tableSignalements;
    @FXML private TableColumn<SignalementRow, String> colId;
    @FXML private TableColumn<SignalementRow, String> colType;
    @FXML private TableColumn<SignalementRow, String> colLieu;
    @FXML private TableColumn<SignalementRow, String> colDescription;
    @FXML private TableColumn<SignalementRow, String> colDate;
    @FXML private TableColumn<SignalementRow, String> colStatut;

    // Boutons d'action en bas du tableau
    @FXML private Button btnVoirSuivi;
    @FXML private Button btnVoirDetail;

    // Liste principale contenant tous les signalements
    private final ObservableList<SignalementRow> donneesSignalements = FXCollections.observableArrayList();
    // Liste filtrée dynamiquement selon la recherche et les ComboBox
    private FilteredList<SignalementRow> listeFiltree;

    @FXML
    public void initialize() {
        // Associe chaque colonne du TableView à la propriété correspondante
        colId.setCellValueFactory(data -> data.getValue().idProperty());
        colType.setCellValueFactory(data -> data.getValue().typeProperty());
        colLieu.setCellValueFactory(data -> data.getValue().lieuProperty());
        colDescription.setCellValueFactory(data -> data.getValue().descriptionProperty());
        colDate.setCellValueFactory(data -> data.getValue().dateProperty());
        colStatut.setCellValueFactory(data -> data.getValue().statutProperty());
        dpFiltreDate.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());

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
        btnVoirDetail.setOnAction(e -> afficherSelection("Détail du signalement"));
        btnVoirSuivi.setOnAction(e -> afficherSelection("Suivi de traitement"));
    }

    // Ajoute 3 signalements réalistes de Gabès pour tester l'interface
    private void chargerDonneesDemo() {
        donneesSignalements.addAll(
                new SignalementRow("SIG-001", "Pollution de l'air", "Chott Essalem", "Fumée dense et odeur soufrée près de la zone industrielle.", "10/12/2026", "EN_COURS"),
                new SignalementRow("SIG-002", "Pollution marine", "Plage de Gabès", "Rejets liquides inhabituels observés sur le littoral.", "11/12/2026", "NOUVEAU"),
                new SignalementRow("SIG-003", "Sécurité alimentaire", "Marché Central", "Produits de la mer exposés sans chaîne du froid.", "12/12/2026", "TRAITE"),
                new SignalementRow("SIG-004", "Pollution de l'air", "Chenini", "Signalement en doublon déjà traité par les services.", "12/12/2026", "REJETE")
        );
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
                    || sig.getLieu().toLowerCase().contains(recherche)
                    || sig.getDescription().toLowerCase().contains(recherche)
                    || sig.getId().toLowerCase().contains(recherche);

            boolean matchType = typeChoisi == null || typeChoisi.equals("Toutes les catégories")
                    || sig.getType().equals(typeChoisi);

            boolean matchStatut = statutChoisi == null || statutChoisi.equals("Tous les statuts")
                    || sig.getStatut().equals(statutChoisi);

            boolean matchDate = dateFormatee.isEmpty()
                    || sig.getDate().equals(dateFormatee);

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
            Parent root = FXMLLoader.load(getClass().getResource("/views/DepotSignalementView.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Gabès Respire - Nouveau signalement");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Vérifie qu'une ligne est sélectionnée avant d'ouvrir le détail ou le suivi
    private void afficherSelection(String titreAction) {
        SignalementRow selection = tableSignalements.getSelectionModel().getSelectedItem();
        if (selection == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune sélection");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner un signalement dans le tableau.");
            alert.showAndWait();
            return;
        }

        // Sera remplacé par l'ouverture des écrans 3 (Détail) et 4 (Suivi) !
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle(titreAction);
        info.setHeaderText(selection.getId() + " - " + selection.getType());
        info.setContentText("Lieu : " + selection.getLieu() + "\nStatut actuel : " + selection.getStatut() + "\n\n" + selection.getDescription());
        info.showAndWait();
    }

    // Classe interne légère pour représenter une ligne du tableau JavaFX
    public static class SignalementRow {
        private final SimpleStringProperty id;
        private final SimpleStringProperty type;
        private final SimpleStringProperty lieu;
        private final SimpleStringProperty description;
        private final SimpleStringProperty date;
        private final SimpleStringProperty statut;

        public SignalementRow(String id, String type, String lieu, String description, String date, String statut) {
            this.id = new SimpleStringProperty(id);
            this.type = new SimpleStringProperty(type);
            this.lieu = new SimpleStringProperty(lieu);
            this.description = new SimpleStringProperty(description);
            this.date = new SimpleStringProperty(date);
            this.statut = new SimpleStringProperty(statut);
        }

        public String getId() { return id.get(); }
        public SimpleStringProperty idProperty() { return id; }
        public String getType() { return type.get(); }
        public SimpleStringProperty typeProperty() { return type; }
        public String getLieu() { return lieu.get(); }
        public SimpleStringProperty lieuProperty() { return lieu; }
        public String getDescription() { return description.get(); }
        public SimpleStringProperty descriptionProperty() { return description; }
        public String getDate() { return date.get(); }
        public SimpleStringProperty dateProperty() { return date; }
        public String getStatut() { return statut.get(); }
        public SimpleStringProperty statutProperty() { return statut; }
    }
}
