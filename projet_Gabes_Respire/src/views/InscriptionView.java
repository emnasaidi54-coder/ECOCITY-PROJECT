package views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.control.Hyperlink;

//InscriptionView affiche le formulaire.
public class InscriptionView {
	
//decalaration des composant de linterface
	private VBox root; //root représente le conteneur principal de la page.
    private TextField champNom;
    private TextField champPrenom;
    private TextField champEmail;
    private TextField champTelephone;
    private TextField champAdresse;
    private PasswordField champMotDePasse;
    private PasswordField champConfirmation;
    private Label labelMessage;
    private Button boutonInscription;
    private Hyperlink lienConnexion;

//construire l'interface graphique
    public InscriptionView() 
    {
        Label titre = new Label("Gabès Respire - Inscription");
        titre.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        champNom = new TextField();
        champNom.setPromptText("Nom");//affiche le mot « Nom » à l'intérieur du champ tant que

        champPrenom = new TextField();
        champPrenom.setPromptText("Prénom");

        champEmail = new TextField();
        champEmail.setPromptText("Email");

        champTelephone = new TextField();
        champTelephone.setPromptText("Téléphone (8 chiffres)");

        champAdresse = new TextField();
        champAdresse.setPromptText("Adresse");

        champMotDePasse = new PasswordField();
        champMotDePasse.setPromptText("Mot de passe (8 caractères minimum)");

        champConfirmation = new PasswordField();
        champConfirmation.setPromptText("Confirmer le mot de passe");

        labelMessage = new Label();
        labelMessage.setStyle("-fx-text-fill: red;");

        boutonInscription = new Button("S'inscrire");
        boutonInscription.setMaxWidth(Double.MAX_VALUE);//permet au bouton de prendre toute la largeur disponible.
        
        lienConnexion = new Hyperlink("Déjà un compte ? Se connecter");//accéder à la page de connexion.
        
        //organisation des composants
        root = new VBox(10);//vertical
        root.setAlignment(Pos.CENTER);//au centre
        root.setPadding(new Insets(30));//marge intérieure de 30 pixels.
        
        //ajouter les composant dans root dans lorder
        root.getChildren().addAll(titre, champNom, champPrenom, champEmail,
                champTelephone, champAdresse, champMotDePasse, champConfirmation,
                labelMessage, boutonInscription, lienConnexion);
    }
    
//recuperation du conteneur
    public VBox getRoot() { return root; }
    
//récupèration du texte saisie
    public String getNom() { return champNom.getText(); }
    public String getPrenom() { return champPrenom.getText(); }
    public String getEmail() { return champEmail.getText(); }
    public String getTelephone() { return champTelephone.getText(); }
    public String getAdresse() { return champAdresse.getText(); }
    public String getMotDePasse() { return champMotDePasse.getText(); }
    public String getConfirmation() { return champConfirmation.getText(); }

//récupérer le bouton et le lien pour leur associer des actions
    public Button getBoutonInscription() { return boutonInscription; }
    public Hyperlink getLienConnexion() { return lienConnexion; }

//afficher les msg derreur et de succee :Met le texte en rouge/vert et affiche le message reçu en paramètre.
    public void afficherErreur(String message) {
        labelMessage.setStyle("-fx-text-fill: red;");
        labelMessage.setText(message);
    }
    public void afficherSucces(String message) {
        labelMessage.setStyle("-fx-text-fill: green;");
        labelMessage.setText(message);
    }
}
