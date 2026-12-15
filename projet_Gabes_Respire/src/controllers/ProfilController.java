package controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Citoyen;
import models.Signalement;
import services.GestionnaireSignalement;

public class ProfilController {

    //éléments de profileview.fxml
    @FXML private Button menuNotifications;
    @FXML private Label labelCompte;
    @FXML private Label labelNomComplet;
    @FXML private Label labelEmail;
    @FXML private Label labelTelephone;
    @FXML private Label labelAdresse;
    @FXML private VBox zoneLecture;
    @FXML private VBox zoneEdition;
    @FXML private TextField champNom;
    @FXML private TextField champPrenom;
    @FXML private TextField champTelephone;
    @FXML private TextField champAdresse;
    @FXML private Label labelMessage;
    @FXML private Button boutonModifier;
    @FXML private Button boutonEnregistrer;
    @FXML private Button boutonAnnuler;
    @FXML private Button boutonDeconnexion;
    @FXML private ListView<String> listeSignalements;
    @FXML private Button menuAccueil;
    @FXML private Button menuMesSignalement;

    @FXML private javafx.scene.layout.BorderPane borderPanePrincipal;
    @FXML private Button menuProfil;


    private Stage stage;
    private ConnexionController connexionController;
    private Citoyen citoyen;   // le citoyen connecté

    public ProfilController(Stage stage, ConnexionController connexionController, Citoyen citoyen) {
        this.stage = stage;
        this.connexionController = connexionController;
        this.citoyen = citoyen;
    }

    // charge profileview.fxml et l'affiche
    public void afficher() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ProfilView.fxml"));
            loader.setController(this);
            Parent racine = loader.load();
            stage.setScene(new Scene(racine));
            stage.setTitle("Gabès Respire - Mon profil");
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger profileview.fxml", e);
        }
    }

    @FXML
    private void initialize() {
        boutonModifier.setOnAction(e -> basculerEdition(true));
        boutonAnnuler.setOnAction(e -> { remplirVue(); basculerEdition(false); });
        boutonEnregistrer.setOnAction(e -> onEnregistrer());
        boutonDeconnexion.setOnAction(e -> onDeconnexion());
        menuProfil.setOnAction(e -> afficher());
        menuNotifications.setOnAction(e -> onNotifications());
        menuAccueil.setOnAction(e -> new EspaceCitoyenController(stage, connexionController, citoyen).afficher());
        menuMesSignalement.setOnAction(e -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ListeSignalementsView.fxml"));
                Parent root = loader.load();

                ListeSignalementsController ctrl = loader.getController();
                ctrl.configurerUtilisateur(false, citoyen.getId());

                borderPanePrincipal.setCenter(root);

                String styleActif = "-fx-background-color: #F5E9D3; -fx-background-radius: 6; -fx-alignment: CENTER_LEFT; -fx-font-weight: bold; -fx-text-fill: #14283F; -fx-cursor: hand;";
                String styleInactif = "-fx-background-color: transparent; -fx-alignment: CENTER_LEFT; -fx-text-fill: #14283F; -fx-cursor: hand;";

                menuProfil.setStyle(styleInactif);
                menuMesSignalement.setStyle(styleActif);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        remplirVue();
    }

    // remplit l'écran avec les données du citoyen
    private void remplirVue() {
        labelCompte.setText("Compte citoyen · " + citoyen.getPrenom() + " " + citoyen.getNom());
        labelNomComplet.setText(citoyen.getPrenom() + " " + citoyen.getNom());
        labelEmail.setText(citoyen.getEmail());
        labelTelephone.setText(citoyen.getTelephone());
        labelAdresse.setText(citoyen.getAdresse());

        champNom.setText(citoyen.getNom());
        champPrenom.setText(citoyen.getPrenom());
        champTelephone.setText(citoyen.getTelephone());
        champAdresse.setText(citoyen.getAdresse());

        listeSignalements.getItems().clear();
        for (Signalement s : GestionnaireSignalement.getInstance().getSignalementsParCitoyen(citoyen.getId())) {
            listeSignalements.getItems().add(
                    s.getIdSignalement() + " - " + s.getStatut() + " - " + s.getDescription());
        }
    }

    // affiche soit le mode lecture, soit le mode édition
    private void basculerEdition(boolean edition) {
        zoneLecture.setVisible(!edition);
        zoneLecture.setManaged(!edition);
        zoneEdition.setVisible(edition);
        zoneEdition.setManaged(edition);
        boutonModifier.setVisible(!edition);
        boutonModifier.setManaged(!edition);
        labelMessage.setText("");
    }

    // bouton "Enregistrer"
    private void onEnregistrer() {
        String tel = champTelephone.getText();
        if (tel == null || !tel.matches("^\\d{8}$")) {
            afficherMessage("Téléphone invalide (8 chiffres).", false);
            return;
        }
        try {
            citoyen.modifierProfil(champNom.getText(), champPrenom.getText(), tel);
            citoyen.setAdresse(champAdresse.getText());
            remplirVue();
            basculerEdition(false);
            afficherMessage("Profil mis à jour.", true);
        } catch (IllegalArgumentException ex) {
            afficherMessage(ex.getMessage(), false);
        }
    }

    // bouton "Se déconnecter"
    private void onDeconnexion() {
        citoyen.seDeconnecter();
        connexionController.afficher(stage);
    }

    // rouge pour une erreur, vert pour un succès
    private void afficherMessage(String message, boolean succes) {
        labelMessage.setStyle(succes
                ? "-fx-text-fill: #2E7D32; -fx-font-weight: bold;"
                : "-fx-text-fill: #B83227; -fx-font-weight: bold;");
        labelMessage.setText(message);
    }


    private void onNotifications() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/notifications.fxml"));
            Parent racine = loader.load();   // fx:controller est dans son FXML : pas de setController ici
            NotificationController nc = loader.getController();
            nc.setIdUtilisateur(citoyen.getId());
            Stage fenetre = new Stage();
            fenetre.initOwner(stage);
            fenetre.setTitle("Gabès Respire - Notifications");
            fenetre.setScene(new Scene(racine, 900, 650));
            fenetre.show();
        } catch (IOException e) {
            labelMessage.setStyle("-fx-text-fill: #B83227; -fx-font-weight: bold;");
            labelMessage.setText("Impossible d'ouvrir les notifications.");
        }
    }
}