package controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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

public class ConnexionController {

    // éléments de ConnexionView.fxml (mêmes noms que les fx:id)
    @FXML private TextField champEmail;
    @FXML private PasswordField champMotDePasse;
    @FXML private Label labelMessage;
    @FXML private Button boutonConnexion;
    @FXML private Hyperlink lienInscription;

    // données
    private List<Citoyen> citoyens;
    private int compteur = 1;
    private Stage stage;

    public ConnexionController() {
        citoyens = new ArrayList<>();
        // Compte de test
        citoyens.add(new Citoyen("C001", "Ben Ali", "Sami", "test@gabes.tn",
                "Test1234", "22334455", "Gabès Ville"));
    }

    // charge ConnexionView.fxml et l'affiche dans la fenêtre
    public void afficher(Stage stage) {
        this.stage = stage;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ConnexionView.fxml"));
            loader.setController(this);   // on réutilise CET objet (même liste de citoyens)
            Parent racine = loader.load();
            stage.setScene(new Scene(racine));
            stage.setTitle("Gabès Respire - Connexion");
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger ConnexionView.fxml", e);
        }
    }

    // appelée automatiquement par JavaFX après le chargement du FXML
    @FXML
    private void initialize() {
        boutonConnexion.setOnAction(e -> onConnexion());
        lienInscription.setOnAction(e -> new InscriptionController(stage, this).afficher());
    }

    private void onConnexion() {
        String email = champEmail.getText();
        String mdp = champMotDePasse.getText();

        if (email.isBlank() || mdp.isBlank()) {
            afficherMessage("Veuillez remplir l'email et le mot de passe.", false);
            return;
        }

        Citoyen c = connecter(email, mdp);
        if (c != null) {
            new ProfilController(stage, this, c).afficher();
        } else {
            afficherMessage("Email ou mot de passe incorrect.", false);
        }
    }

    // rouge  pour une erreur, vert pour un succès
    private void afficherMessage(String message, boolean succes) {
        labelMessage.setStyle(succes ? "-fx-text-fill: #2E7D32;" : "-fx-text-fill: #B83227;");
        labelMessage.setText(message);
    }

    public Citoyen inscrire(String nom, String prenom, String email,
                            String motDePasse, String telephone, String adresse) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Nom et prénom obligatoires.");
        }
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Email invalide.");
        }
        if (motDePasse == null || motDePasse.length() < 8) {
            throw new IllegalArgumentException("Mot de passe : 8 caractères minimum.");
        }
        if (telephone == null || !telephone.matches("^\\d{8}$")) {
            throw new IllegalArgumentException("Téléphone invalide (8 chiffres).");
        }
        for (Citoyen c : citoyens) {
            if (c.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("Cette adresse email existe déjà.");
            }
        }
        compteur++;
        String id = String.format("C%03d", compteur);
        Citoyen nouveau = new Citoyen(id, nom, prenom, email, motDePasse, telephone, adresse);
        citoyens.add(nouveau);
        return nouveau;
    }

    public Citoyen connecter(String email, String motDePasse) {
        for (Citoyen c : citoyens) {
            if (c.seConnecter(email, motDePasse)) {
                return c;
            }
        }
        return null;
    }

    public List<Citoyen> getCitoyens() {
        return new ArrayList<>(citoyens);
    }
}
