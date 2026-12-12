package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class SignalementController {

    @FXML private ComboBox<String> comboType;
    @FXML private TextField txtLieu;
    @FXML private TextArea txtDescription;
    @FXML private Button btnAjouterPiece;
    @FXML private Label lblPieceJointe;
    @FXML private ImageView imgApercu;
    @FXML private Button btnAnnuler;
    @FXML private Button btnConfirmer;
    @FXML private Button btnFermer;

    private File fichierSelectionne;

    @FXML
    public void initialize() {
        // 1. Remplir les 3 catégories du diagramme de classes
        comboType.getItems().addAll(
                "Pollution de l'air",
                "Pollution marine",
                "Sécurité alimentaire"
        );

        // 2. Relier les boutons à leurs actions
        btnAjouterPiece.setOnAction(e -> choisirPieceJointe());
        btnConfirmer.setOnAction(e -> envoyerSignalement());
        btnAnnuler.setOnAction(e -> reinitialiserFormulaire());
        btnFermer.setOnAction(e -> fermerFenetre());
    }

    private void choisirPieceJointe() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une pièce jointe");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images & Documents", "*.png", "*.jpg", "*.jpeg", "*.pdf")
        );

        File file = fileChooser.showOpenDialog(btnAjouterPiece.getScene().getWindow());
        if (file != null) {
            fichierSelectionne = file;
            lblPieceJointe.setText(file.getName());

            // Aperçu si c'est une image
            String nom = file.getName().toLowerCase();
            if (nom.endsWith(".png") || nom.endsWith(".jpg") || nom.endsWith(".jpeg")) {
                imgApercu.setImage(new Image(file.toURI().toString()));
            } else {
                imgApercu.setImage(null);
            }
        }
    }

    private void envoyerSignalement() {
        String type = comboType.getValue();
        String lieu = txtLieu.getText();
        String description = txtDescription.getText();

        if (type == null || lieu.isBlank() || description.isBlank()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Champs manquants");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez remplir le type, la localisation et la description.");
            alert.showAndWait();
            return;
        }

        // TODO: Ici on appellera GestionnaireSignalement pour enregistrer le vrai objet Signalement !
        Alert success = new Alert(Alert.AlertType.INFORMATION);
        success.setTitle("Confirmation");
        success.setHeaderText("Signalement envoyé !");
        success.setContentText("Type : " + type + "\nLieu : " + lieu);
        success.showAndWait();

        reinitialiserFormulaire();
    }

    private void reinitialiserFormulaire() {
        comboType.setValue(null);
        txtLieu.clear();
        txtDescription.clear();
        lblPieceJointe.setText("Aucune pièce jointe");
        imgApercu.setImage(null);
        fichierSelectionne = null;
    }

    private void fermerFenetre() {
        Stage stage = (Stage) btnFermer.getScene().getWindow();
        stage.close();
    }
}