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
import services.GestionnaireSignalement;
import services.TacheDeDouis.NotificationService;

import java.io.File;
import java.time.LocalDateTime;
import java.util.UUID;

public class SignalementController {

    // Composants graphiques reliés au fichier DepotSignalementView.fxml
    @FXML private ComboBox<String> comboType;
    @FXML private TextField txtLieu;
    @FXML private TextArea txtDescription;
    @FXML private Button btnAjouterPiece;
    @FXML private Label lblPieceJointe;
    @FXML private ImageView imgApercu;
    @FXML private Button btnAnnuler;
    @FXML private Button btnConfirmer;
    @FXML private Button btnFermer;
    @FXML private VBox boxChampSpecifique;
    @FXML private Label lblChampSpecifique;
    @FXML private TextField txtChampSpecifique;

    // Attribut vide par défaut (sera rempli par l'Espace Citoyen ou la Liste)
    private String citoyenConnecteId;
    // Variable interne pour mémoriser le fichier choisi par l'utilisateur avant l'envoi
    private File fichierSelectionne;
    private final GestionnaireSignalement gestionnaire = GestionnaireSignalement.getInstance();
    private Runnable onSignalementAjoute;

    public void setOnSignalementAjoute(Runnable callback) {
        this.onSignalementAjoute = callback;
    }

    public void setCitoyenConnecteId(String citoyenConnecteId) {
        this.citoyenConnecteId = citoyenConnecteId;
    }

    // Méthode appelée automatiquement par JavaFX juste après le chargement du fichier FXML
    @FXML
    public void initialize() {
        //Remplir les 3 catégories du diagramme de classes
        comboType.getItems().addAll(
                "Pollution de l'air",
                "Pollution marine",
                "Sécurité alimentaire"
        );

        // Relier les boutons à leurs actions
        btnAjouterPiece.setOnAction(e -> choisirPieceJointe());
        btnConfirmer.setOnAction(e -> envoyerSignalement());
        btnAnnuler.setOnAction(e -> reinitialiserFormulaire());
        btnFermer.setOnAction(e -> fermerFenetre());
        // Adapte dynamiquement le champ spécifique selon la catégorie choisie
        comboType.valueProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau == null) {
                boxChampSpecifique.setVisible(false);
                boxChampSpecifique.setManaged(false);
                return;
            }

            boxChampSpecifique.setVisible(true);
            boxChampSpecifique.setManaged(true);
            txtChampSpecifique.clear();

            //suivant la nouvelle catégorie choisie, on adapte le box
            switch (nouveau) {
                case "Pollution de l'air" -> {
                    lblChampSpecifique.setText("Type d'observation *");
                    txtChampSpecifique.setPromptText("Ex : Fumée dense, odeur soufrée, poussière...");
                }
                case "Pollution marine" -> {
                    lblChampSpecifique.setText("Zone littorale *");
                    txtChampSpecifique.setPromptText("Ex : Plage Nord, Port de pêche, Oued Gabès...");
                }
                case "Sécurité alimentaire" -> {
                    lblChampSpecifique.setText("Produit concerné *");
                    txtChampSpecifique.setPromptText("Ex : Poissons frais, fruits de mer, viande...");
                }
            }
        });
    }

    private void choisirPieceJointe() {
        // Crée une nouvelle fenêtre de sélection de fichier
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une pièce jointe");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images & Documents & Videos", "*.png", "*.jpg", "*.jpeg", "*.pdf","*.mp4")
        );

        // Ouvre la fenêtre de choix par-dessus la fenêtre actuelle et récupère le fichier choisi
        File file = fileChooser.showOpenDialog(btnAjouterPiece.getScene().getWindow());
        // Vérifie que l'utilisateur a bien choisi un fichier (et n'a pas cliqué sur Annuler)
        if (file != null) {
            fichierSelectionne = file;
            // Affiche le nom du fichier dans le label prévu à cet effet
            lblPieceJointe.setText(file.getName());

            //  Si le fichier est une image, on affiche sa miniature
            String nom = file.getName().toLowerCase();
            if (nom.endsWith(".png") || nom.endsWith(".jpg") || nom.endsWith(".jpeg")) {
                imgApercu.setImage(new Image(file.toURI().toString()));
            } else {//video
                imgApercu.setImage(null);
            }
        }
    }

    private void envoyerSignalement() {
        // Récupère les informations
        String type = comboType.getValue();
        String lieu = txtLieu.getText();
        String description = txtDescription.getText();

        String specifique = txtChampSpecifique.getText();

        // Vérifie que le champ spécifique est bien rempli en plus des autres
        if (type == null || lieu.isBlank() || description.isBlank() || specifique.isBlank()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Champs manquants");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez remplir tous les champs obligatoires, y compris la précision liée à la catégorie.");
            alert.showAndWait();
            return;
        }


        // Génère un identifiant unique et vérifie qu'il n'existe pas déjà dans le gestionnaire
        String idSig;
        //uuid génère un code unique
        do {
            idSig = "SIG-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        } while (gestionnaire.rechercherSignalement(idSig) != null);

        LocalDateTime maintenant = LocalDateTime.now();

        Signalement nouveauSignalement;
        if (type.equals("Pollution de l'air")) {
            nouveauSignalement = new SignalementAir(citoyenConnecteId, idSig, description.trim(), lieu.trim(), maintenant, maintenant,specifique.trim());
        } else if (type.equals("Pollution marine")) {
            nouveauSignalement = new SignalementMarin(citoyenConnecteId, idSig, description.trim(), lieu.trim(), maintenant, maintenant, specifique.trim());
        } else {
            nouveauSignalement = new SignalementSecuriteAlimentaire(citoyenConnecteId, idSig, description.trim(), lieu.trim(), maintenant, maintenant, specifique.trim());
        }
        // Vérifie si une pièce jointe a été sélectionnée avant l'envoi
        if (fichierSelectionne != null) {
            String idPiece = "PJ-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            String min = fichierSelectionne.getName().toLowerCase();
            String typeFichier = (min.endsWith(".png") || min.endsWith(".jpg") || min.endsWith(".jpeg")) ? "photo"
                    : (min.endsWith(".mp4") || min.endsWith(".mov") || min.endsWith(".avi")) ? "vidéo" : "document";

            nouveauSignalement.ajouterPieceJointe(
                    new PieceJointe(idPiece, fichierSelectionne.getName(), typeFichier, fichierSelectionne.getAbsolutePath(), maintenant)
            );
        }

        gestionnaire.ajouterSignalement(nouveauSignalement);
        if (onSignalementAjoute != null) {// Vérifie si un écran parent écoute l'ajout d'un signalement
            onSignalementAjoute.run();//Déclenche le rafraîchissement automatique du tableau dans l'écran liste
        }
        // Notification au citoyen
        if (citoyenConnecteId != null && !citoyenConnecteId.isBlank()) {
            String idNotif = "NOTIF-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            String titre = "Signalement enregistré (" + nouveauSignalement.getIdSignalement() + ")";
            String message = "Votre signalement (" + nouveauSignalement.getCategorie()
                    + ") a bien été déposé et est en attente de traitement.";
            NotificationService.getInstance().envoyer(new Notification(idNotif, citoyenConnecteId, titre, message));
        }

        // Notification à l'administrateur ("ADM-01")
        String idNotifAdmin = "NOTIF-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String titreAdmin = "Nouveau signalement (" + nouveauSignalement.getIdSignalement() + ")";
        String messageAdmin = "Un nouveau signalement (" + nouveauSignalement.getCategorie()
                + ") a été déposé à " + lieu.trim() + " par le citoyen " + citoyenConnecteId + ".";
        NotificationService.getInstance().envoyer(new Notification(idNotifAdmin, "ADM-01", titreAdmin, messageAdmin));

        Alert success = new Alert(Alert.AlertType.INFORMATION);
        success.setTitle("Confirmation");
        success.setHeaderText("Signalement " + idSig + " enregistré !");
        success.setContentText("Type : " + type + "\nLieu : " + lieu + "\nStatut : " + nouveauSignalement.getStatut());
        success.showAndWait();

        // Vide les champs du formulaire après confirmation
        reinitialiserFormulaire();
    }
    // Méthode qui vide tous les champs du formulaire
    private void reinitialiserFormulaire() {
        comboType.setValue(null);
        txtLieu.clear();
        txtDescription.clear();
        txtChampSpecifique.clear();
        lblPieceJointe.setText("Aucune pièce jointe");
        imgApercu.setImage(null);
        fichierSelectionne = null;
    }

    private void fermerFenetre() {
        Stage stage = (Stage) btnFermer.getScene().getWindow();
        stage.close();
    }
}