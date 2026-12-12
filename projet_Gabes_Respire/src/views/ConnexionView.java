package views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class ConnexionView {

    // déclaration des composant de l'interface
    private VBox root;                    // conteneur principal de la page
    private TextField champEmail;
    private PasswordField champMotDePasse;
    private Label labelMessage;
    private Button boutonConnexion;
    private Hyperlink lienInscription;

    // construction de l'interface graphique
    public ConnexionView() {
        Label titre = new Label("Gabès Respire - Connexion");
        titre.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        champEmail = new TextField();
        champEmail.setPromptText("Email");

        champMotDePasse = new PasswordField();
        champMotDePasse.setPromptText("Mot de passe");

        labelMessage = new Label();
        labelMessage.setStyle("-fx-text-fill: red;");

        boutonConnexion = new Button("Se connecter");
        boutonConnexion.setMaxWidth(Double.MAX_VALUE); // prend toute la largeur

        lienInscription = new Hyperlink("Pas de compte ? Créer un compte");

        // organisation des composants
        root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.getChildren().addAll(titre, champEmail, champMotDePasse,
                labelMessage, boutonConnexion, lienInscription);
    }

    // récupération du conteneur
    public VBox getRoot() { return root; }

    // récupération du texte saisi
    public String getEmail() { return champEmail.getText(); }
    public String getMotDePasse() { return champMotDePasse.getText(); }

    // récupération du bouton et du lien pour leur associer des actions
    public Button getBoutonConnexion() { return boutonConnexion; }
    public Hyperlink getLienInscription() { return lienInscription; }

    // affichage des messages (rouge pour une erreur, vert pour un succès)
    public void afficherErreur(String message) {
        labelMessage.setStyle("-fx-text-fill: red;");
        labelMessage.setText(message);
    }

    public void afficherSucces(String message) {
        labelMessage.setStyle("-fx-text-fill: green;");
        labelMessage.setText(message);
    }
}