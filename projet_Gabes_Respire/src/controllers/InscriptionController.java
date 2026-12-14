package controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import models.Citoyen;

public class InscriptionController {

	// éléments de InscriptionView.fxml (mêmes noms que les fx:id)
	@FXML private TextField champNom;
	@FXML private TextField champPrenom;
	@FXML private TextField champEmail;
	@FXML private TextField champTelephone;
	@FXML private TextField champAdresse;
	@FXML private PasswordField champMotDePasse;
	@FXML private PasswordField champConfirmation;
	@FXML private Label labelMessage;
	@FXML private Button boutonInscription;
	@FXML private Hyperlink lienConnexion;

	private Stage stage;
	private ConnexionController connexionController; // contient la liste des citoyens

	public InscriptionController(Stage stage, ConnexionController connexionController) {
		this.stage = stage;
		this.connexionController = connexionController;
	}

	// charge InscriptionView.fxml et l'affiche
	public void afficher() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/InscriptionView.fxml"));
			loader.setController(this);
			Parent racine = loader.load();
			stage.setScene(new Scene(racine));
			stage.setTitle("Gabès Respire - Inscription");
			stage.show();
		} catch (IOException e) {
			throw new RuntimeException("Impossible de charger InscriptionView.fxml", e);
		}
	}

	@FXML
	private void initialize() {
		boutonInscription.setOnAction(e -> onInscription());
		lienConnexion.setOnAction(e -> connexionController.afficher(stage));
	}

	private void onInscription() {
		if (!champMotDePasse.getText().equals(champConfirmation.getText())) {
			afficherMessage("Les mots de passe ne correspondent pas.", false);
			return;
		}
		try {
			String motDePasse = champMotDePasse.getText();
			Citoyen c = connexionController.inscrire(
					champNom.getText(), champPrenom.getText(), champEmail.getText(),
					champMotDePasse.getText(), champTelephone.getText(), champAdresse.getText());
			c.seConnecter(c.getEmail(), motDePasse);
			models.GestionnaireAcces.ouvrirSession(c);

			new ProfilController(stage, connexionController, c).afficher();
		} catch (IllegalArgumentException ex) {
			afficherMessage(ex.getMessage(), false);
		}
	}

	private void afficherMessage(String message, boolean succes) {
		labelMessage.setStyle(succes ? "-fx-text-fill: #2E7D32;" : "-fx-text-fill: #B83227;");
		labelMessage.setText(message);
	}
}
