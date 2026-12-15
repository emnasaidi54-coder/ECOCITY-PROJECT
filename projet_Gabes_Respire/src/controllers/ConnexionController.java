
package controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import models.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ConnexionController {

    @FXML private TextField champEmail;
    @FXML private PasswordField champMotDePasse;
    @FXML private Label labelMessage;
    @FXML private javafx.scene.control.Button boutonConnexion;
    @FXML private javafx.scene.control.Hyperlink lienInscription;

    private List<Citoyen> citoyens = new ArrayList<>();
    private List<Utilisateur> comptesProfessionnels = new ArrayList<>();
    private static ConnexionController instance;

    private int compteur = 1;
    private Stage stage;

    public ConnexionController() {

        // Compte citoyen de test
        citoyens.add(new Citoyen(
                "C001",
                "Ben Ali",
                "Sami",
                "test@gabes.tn",
                "Test1234",
                "22334455",
                "Gabès Ville"
        ));

        // Compte agent de test
        AgentIntervenant agent = new AgentIntervenant(
                "AG-01",
                "Trabelsi",
                "Salma",
                "salma.trabelsi@gabes-respire.tn",
                "agent123",
                "+216 55 111 222",
                "Qualité de l'air"
        );

        // Compte expert de test
        Expert expert = new Expert(
                "EXP-01",
                "Mansour",
                "Nabil",
                "nabil.mansour@gabes-respire.tn",
                "expert123",
                "+216 55 333 444",
                "Chimie environnementale"
        );

        // Compte administrateur de test
        Administrateur admin = new Administrateur(
                "ADM-01",
                "Ben Youssef",
                "Leila",
                "leila.admin@gabes-respire.tn",
                "admin123",
                "+216 55 999 000",
                "SUPER_ADMIN"
        );

        // Ajouter les comptes professionnels
        comptesProfessionnels.add(agent);
        comptesProfessionnels.add(expert);
        comptesProfessionnels.add(admin);

        // L'administrateur gère les comptes agent et expert
        admin.ajouterUtilisateur(agent);
        admin.ajouterUtilisateur(expert);
    }

    public static ConnexionController getInstance() {
        if (instance == null) {
            instance = new ConnexionController();
        }
        return instance;
    }

    // Afficher la fenêtre de connexion
    public void afficher(Stage stage) {
        this.stage = stage;

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/ConnexionView.fxml")
            );

            loader.setController(this);

            Parent root = loader.load();

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Connexion - Gabès Respire");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize() {

        boutonConnexion.setOnAction(event -> onConnexion());

        lienInscription.setOnAction(event -> {
            InscriptionController inscription =
                    new InscriptionController( stage,this);

            inscription.afficher();
        });
    }

    // Vérifier les informations de connexion
    @FXML
    private void onConnexion() {

        String email = champEmail.getText().trim();
        String motDePasse = champMotDePasse.getText();

        if (email.isEmpty() || motDePasse.isEmpty()) {
            afficherMessage("Veuillez remplir tous les champs.", false);
            return;
        }

        Utilisateur utilisateur = connecterUtilisateur(email, motDePasse);

        if (utilisateur == null) {
            afficherMessage("Email ou mot de passe incorrect.", false);
            return;
        }

        try {
            GestionnaireAcces.ouvrirSession(utilisateur);

            if (utilisateur instanceof Citoyen) {

                Citoyen citoyen = (Citoyen) utilisateur;

                ProfilController profil =
                        new ProfilController(stage, this, citoyen);

                profil.afficher();

            } else if (utilisateur instanceof AgentIntervenant) {

                ouvrirVueProfessionnelle(
                        "/views/EspaceAgentView.fxml",
                        "Espace Agent - Gabès Respire",
                        "ESPACE_AGENT"
                );

            } else if (utilisateur instanceof Expert) {

                ouvrirVueProfessionnelle(
                        "/views/EspaceExpertView.fxml",
                        "Espace Expert - Gabès Respire",
                        "ESPACE_EXPERT"
                );

            } else if (utilisateur instanceof Administrateur) {

                ouvrirVueProfessionnelle(
                        "/views/EspaceAdminView.fxml",
                        "Espace Administrateur - Gabès Respire",
                        "ESPACE_ADMIN"
                );
            }

        } catch (SecurityException e) {
            afficherMessage(e.getMessage(), false);
        }
    }

    // Rechercher l'utilisateur dans les listes
    private Utilisateur connecterUtilisateur(String email, String motDePasse) {

        // Vérifier les citoyens
        for (Citoyen citoyen : citoyens) {

            if (citoyen.seConnecter(email, motDePasse)) {
                return citoyen;
            }
        }

        // Vérifier les comptes professionnels
        for (Utilisateur utilisateur : comptesProfessionnels) {

            if (utilisateur.seConnecter(email, motDePasse)) {
                return utilisateur;
            }
        }

        return null;
    }

    // Ouvrir l'espace correspondant au rôle
    private void ouvrirVueProfessionnelle(
            String cheminFXML,
            String titre,
            String espace) {

        try {

            GestionnaireAcces.verifierAutorisation(espace);

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(cheminFXML)
            );

            Parent root = loader.load();

            stage.setScene(new Scene(root));
            stage.setTitle(titre);
            stage.show();

        } catch (IOException | SecurityException e) {

            GestionnaireAcces.fermerSession();

            afficherMessage(
                    "Impossible d'ouvrir cet espace : " + e.getMessage(),
                    false
            );
        }
    }

    // Inscription d'un nouveau citoyen
    public Citoyen inscrire(
            String nom,
            String prenom,
            String email,
            String motDePasse,
            String telephone,
            String ville) {

        if (nom == null || nom.trim().isEmpty()
                || prenom == null || prenom.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || motDePasse == null || motDePasse.length() < 8
                || telephone == null || !telephone.matches("\\d{8}")) {

            return null;
        }

        // Vérifier si l'email existe déjà
        for (Utilisateur utilisateur : getTousLesUtilisateurs()) {

            if (utilisateur.getEmail().equalsIgnoreCase(email.trim())) {
                return null;
            }
        }

        String id = String.format("C%03d", ++compteur);

        Citoyen nouveau = new Citoyen(
                id,
                nom.trim(),
                prenom.trim(),
                email.trim(),
                motDePasse,
                telephone,
                ville
        );

        citoyens.add(nouveau);

        return nouveau;
    }

    // Ajouter un compte professionnel à la liste de connexion
    public boolean ajouterCompteProfessionnel(Utilisateur nouveau) {

        if (nouveau == null) {
            return false;
        }

        for (Utilisateur utilisateur : getTousLesUtilisateurs()) {

            if (utilisateur.getEmail().equalsIgnoreCase(nouveau.getEmail())) {
                return false;
            }
        }

        comptesProfessionnels.add(nouveau);
        return true;
    }

    // Récupérer tous les utilisateurs
    public List<Utilisateur> getTousLesUtilisateurs() {

        List<Utilisateur> tous = new ArrayList<>();

        tous.addAll(citoyens);
        tous.addAll(comptesProfessionnels);

        return tous;
    }

    public List<Citoyen> getCitoyens() {
        return new ArrayList<>(citoyens);
    }

    private void afficherMessage(String message, boolean succes) {

        if (labelMessage != null) {
            labelMessage.setText(message);
        }
    }
}


