package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import models.*;
import models.TacheDeDouis.Notification;
import services.TacheDeDouis.NotificationService;

import java.awt.Desktop;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.UUID;

public class DetailSignalementController {

    // En-tête
    @FXML private Label lblTitreId;
    @FXML private Label lblBadgeStatut;
    @FXML private Button btnFermer;

    // Informations générales
    @FXML private Label lblCategorie;
    @FXML private Label lblLocalisation;
    @FXML private Label lblDateObservation;
    @FXML private Label lblDateSignalement;
    @FXML private Label lblTitreSpecifique;
    @FXML private Label lblValeurSpecifique;
    @FXML private Label lblDescription;

    // Pièces jointes
    @FXML private Button btnAjouterPiece;
    @FXML private ListView<PieceJointe> listPiecesJointes;
    @FXML private ImageView imgApercuPiece;
    @FXML private Label lblInfoPiece;
    @FXML private Button btnOuvrirPiece;

    // Suivi & Historique (Contrôle d'accès via boxMajStatut)
    @FXML private VBox boxMajStatut;
    @FXML private ComboBox<StatutSignalement> comboNouveauStatut;
    @FXML private Button btnAppliquerStatut;
    @FXML private ListView<String> listHistorique;
    @FXML private Button btnSupprimerPiece;
    private boolean peutModifierDossier;
    private final DateTimeFormatter formatComplet = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Signalement signalementActuel;
    private Runnable onSignalementModifie;

    // Configure l'affichage personnalisé de la liste des pièces jointes et les écouteurs d'actions
    @FXML
    public void initialize() {
        // CellFactory : formate chaque objet PieceJointe sous la forme "[TYPE] nom_fichier"
        listPiecesJointes.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(PieceJointe item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("[" + item.getTypeFichier().toUpperCase() + "] " + item.getNomFichier());
                }
            }
        });

        listPiecesJointes.getSelectionModel().selectedItemProperty().addListener((obs, ancien, piece) -> {
            afficherApercuPiece(piece);
        });

        btnOuvrirPiece.setOnAction(e -> ouvrirFichierExterne());
        btnSupprimerPiece.setOnAction(e -> supprimerPieceSelectionnee());
        btnAjouterPiece.setOnAction(e -> ajouterNouvellePiece());
        btnAppliquerStatut.setOnAction(e -> changerStatut());
        btnFermer.setOnAction(e -> ((Stage) btnFermer.getScene().getWindow()).close());
    }
    // Configure les données et les droits d'accès de la fiche
    public void setSignalement(Signalement signalement, boolean peutModifierStatut, Runnable callback) {
        this.signalementActuel = signalement;
        this.onSignalementModifie = callback;

        boxMajStatut.setVisible(peutModifierStatut);
        boxMajStatut.setManaged(peutModifierStatut);

        boolean dossierOuvert = signalement.getStatut() == StatutSignalement.NOUVEAU
                || signalement.getStatut() == StatutSignalement.EN_COURS;
        this.peutModifierDossier = peutModifierStatut || dossierOuvert;

        btnAjouterPiece.setVisible(peutModifierDossier);
        btnAjouterPiece.setManaged(peutModifierDossier);
        btnSupprimerPiece.setVisible(peutModifierDossier);
        btnSupprimerPiece.setManaged(peutModifierDossier);

        chargerDonnees();
    }
    // Remplit les labels, l'attribut polymorphe, les pièces jointes et l'historique
    private void chargerDonnees() {
        if (signalementActuel == null) return;

        lblTitreId.setText("Signalement " + signalementActuel.getIdSignalement());
        lblCategorie.setText(signalementActuel.getCategorie());
        lblLocalisation.setText(signalementActuel.getLocalisation());
        lblDateObservation.setText(signalementActuel.getDateObservation().format(formatComplet));
        lblDateSignalement.setText(signalementActuel.getDateSignalement().format(formatComplet));
        lblDescription.setText(signalementActuel.getDescription());

        if (signalementActuel instanceof SignalementAir air) {
            lblTitreSpecifique.setText("Type d'observation :");
            lblValeurSpecifique.setText(air.getTypeObservation());
        } else if (signalementActuel instanceof SignalementMarin marin) {
            lblTitreSpecifique.setText("Zone littorale :");
            lblValeurSpecifique.setText(marin.getZoneLittorale());
        } else if (signalementActuel instanceof SignalementSecuriteAlimentaire alim) {
            lblTitreSpecifique.setText("Produit concerné :");
            lblValeurSpecifique.setText(alim.getProduitConcerne());
        }

        // Ne proposer que les transitions autorisées
        var statutsAutorises = Arrays.stream(StatutSignalement.values())
                .filter(signalementActuel::peutPasserA)
                .toList();
        comboNouveauStatut.getItems().setAll(statutsAutorises);
        comboNouveauStatut.setDisable(statutsAutorises.isEmpty());
        btnAppliquerStatut.setDisable(statutsAutorises.isEmpty());
        if (!statutsAutorises.isEmpty()) {
            comboNouveauStatut.getSelectionModel().selectFirst();
        }
        mettreAJourBadgeStatut(signalementActuel.getStatut());

        listPiecesJointes.getItems().setAll(signalementActuel.getPiecesJointes());
        listHistorique.getItems().setAll(signalementActuel.getHistorique());

        if (!signalementActuel.getPiecesJointes().isEmpty()) {
            listPiecesJointes.getSelectionModel().selectFirst();
        }
    }
    // Change le texte et la couleur du badge selon le statut
    private void mettreAJourBadgeStatut(StatutSignalement statut) {
        lblBadgeStatut.setText(statut.name());
        String styleBase = "-fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 20; -fx-padding: 4 12 4 12;";
        switch (statut) {
            case NOUVEAU -> lblBadgeStatut.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #B45309;" + styleBase);
            case EN_COURS -> lblBadgeStatut.setStyle("-fx-background-color: #DBEAFE; -fx-text-fill: #1D4ED8;" + styleBase);
            case TRAITE -> lblBadgeStatut.setStyle("-fx-background-color: #E6F2EF; -fx-text-fill: #1F7A6E;" + styleBase);
            case REJETE -> lblBadgeStatut.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #B91C1C;" + styleBase);
        }
    }
    // Affiche les détails et la miniature d'une pièce jointe sélectionnée
    private void afficherApercuPiece(PieceJointe piece) {
        if (piece == null) {
            imgApercuPiece.setImage(null);
            lblInfoPiece.setText("Aucune pièce jointe sélectionnée.");
            btnOuvrirPiece.setDisable(true);
            btnSupprimerPiece.setDisable(true);
            return;
        }

        btnOuvrirPiece.setDisable(false);
        btnSupprimerPiece.setDisable(!peutModifierDossier);
        lblInfoPiece.setText(piece.getNomFichier() + "\nAjoutée le : " + piece.getDateAjout().format(formatComplet));

        File fichier = new File(piece.getCheminFichier());
        if (fichier.exists() && piece.getTypeFichier().equalsIgnoreCase("photo")) {
            imgApercuPiece.setImage(new Image(fichier.toURI().toString()));
        } else {
            imgApercuPiece.setImage(null);
        }
    }

    private void supprimerPieceSelectionnee() {
        PieceJointe piece = listPiecesJointes.getSelectionModel().getSelectedItem();
        if (piece == null || signalementActuel == null) return;

        if (signalementActuel.supprimerPieceJointe(piece)) {
            listPiecesJointes.getItems().setAll(signalementActuel.getPiecesJointes());
            listHistorique.getItems().setAll(signalementActuel.getHistorique());
            if (!signalementActuel.getPiecesJointes().isEmpty()) {
                listPiecesJointes.getSelectionModel().selectFirst();
            } else {
                afficherApercuPiece(null);
            }
        }
    }
    // Ouvre la pièce jointe sélectionnée avec l'application par défaut de Windows
    private void ouvrirFichierExterne() {
        PieceJointe piece = listPiecesJointes.getSelectionModel().getSelectedItem();
        if (piece == null) return;

        File fichier = new File(piece.getCheminFichier());
        if (!fichier.exists()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Fichier introuvable");
            alert.setHeaderText(null);
            alert.setContentText("Le fichier n'existe pas à l'emplacement : " + piece.getCheminFichier());
            alert.showAndWait();
            return;
        }

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(fichier);
            }
        } catch (Exception ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur d'ouverture");
            alert.setHeaderText(null);
            alert.setContentText("Impossible d'ouvrir ce fichier sur ce système.");
            alert.showAndWait();
        }
    }
    // Applique un nouveau statut choisi par l'Admin/Agent
    private void changerStatut() {
        StatutSignalement choisi = comboNouveauStatut.getValue();
        if (choisi == null || signalementActuel == null || !signalementActuel.peutPasserA(choisi)) {
            return;
        }

        signalementActuel.setStatut(choisi);
        // Envoyer une notification au citoyen auteur du signalement
        String idCitoyen = signalementActuel.getIdCitoyen();
        if (idCitoyen != null && !idCitoyen.isBlank()) {
            String idNotif = "NOTIF-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            String titre = "Mise à jour du signalement " + signalementActuel.getIdSignalement();
            String message = "Le statut de votre signalement (" + signalementActuel.getCategorie()
                    + ") est passé à : " + choisi.name() + ".";
            NotificationService.getInstance().envoyer(new Notification(idNotif, idCitoyen, titre, message));
        }
        chargerDonnees(); // Met à jour le badge, l'historique et verrouille les statuts suivants

        if (onSignalementModifie != null) {
            onSignalementModifie.run();
        }
    }
    // Permet d'ajouter une pièce jointe supplémentaire depuis la fiche détail
    private void ajouterNouvellePiece() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Ajouter une pièce jointe au signalement");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images, Vidéos & Documents", "*.png", "*.jpg", "*.jpeg", "*.mp4", "*.mov", "*.avi", "*.pdf")
        );

        File file = fileChooser.showOpenDialog(btnAjouterPiece.getScene().getWindow());
        if (file != null && signalementActuel != null) {
            String idPiece = "PJ-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            String min = file.getName().toLowerCase();
            String typeFichier = (min.endsWith(".png") || min.endsWith(".jpg") || min.endsWith(".jpeg")) ? "photo"
                    : (min.endsWith(".mp4") || min.endsWith(".mov") || min.endsWith(".avi")) ? "vidéo" : "document";

            PieceJointe nouvellePiece = new PieceJointe(idPiece, file.getName(), typeFichier, file.getAbsolutePath(), LocalDateTime.now());
            signalementActuel.ajouterPieceJointe(nouvellePiece);

            listPiecesJointes.getItems().setAll(signalementActuel.getPiecesJointes());
            listPiecesJointes.getSelectionModel().select(nouvellePiece);
            listHistorique.getItems().setAll(signalementActuel.getHistorique());
        }
    }


}