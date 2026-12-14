package controllers;

import java.io.IOException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import models.Citoyen;
import models.Signalement;
import models.SignalementAir;
import models.SignalementMarin;
import models.SignalementSecuriteAlimentaire;
import services.GestionnaireSignalement;

public class EspaceCitoyenController {

    // appel des composant
    @FXML private Label labelBienvenue;
    @FXML private Label labelTotal;
    @FXML private Label labelNouveaux;
    @FXML private Label labelEnCours;
    @FXML private Label labelTraites;
    @FXML private Label labelRejetes;
    @FXML private ListView<String> listeRecents;
    @FXML private Button menuNotifications;
    @FXML private Button menuProfil;
    @FXML private Button boutonNouveauSignalement;
    @FXML private Button boutonDeconnexion;
    @FXML private Button menuMesSignalement;

    @FXML private javafx.scene.layout.BorderPane borderPanePrincipal;
    @FXML private Button menuAccueil;


    private Stage stage;
    private ConnexionController connexionController;
    private Citoyen citoyen;

    public EspaceCitoyenController(Stage stage, ConnexionController connexionController, Citoyen citoyen) {
        this.stage = stage;
        this.connexionController = connexionController;
        this.citoyen = citoyen;
    }

    // charge AccueilView.fxml et l'affichage
    public void afficher() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/AccueilView.fxml"));
            loader.setController(this);
            Parent racine = loader.load();
            stage.setScene(new Scene(racine));
            stage.setTitle("Gabès Respire - Accueil");
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger AccueilView.fxml", e);
        }
    }

    @FXML
    private void initialize() {
        menuAccueil.setOnAction(e -> afficher());
        menuProfil.setOnAction(e -> new ProfilController(stage, connexionController, citoyen).afficher());
        menuNotifications.setOnAction(e -> onNotifications());
        menuMesSignalement.setOnAction(e -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ListeSignalementsView.fxml"));
                Parent root = loader.load();

                ListeSignalementsController ctrl = loader.getController();
                ctrl.configurerUtilisateur(false, citoyen.getId());

                borderPanePrincipal.setCenter(root);
                String styleActif = "-fx-background-color: #F5E9D3; -fx-background-radius: 6; -fx-alignment: CENTER_LEFT; -fx-font-weight: bold; -fx-text-fill: #14283F; -fx-cursor: hand;";
                String styleInactif = "-fx-background-color: transparent; -fx-alignment: CENTER_LEFT; -fx-text-fill: #14283F; -fx-cursor: hand;";

                menuAccueil.setStyle(styleInactif);
                menuMesSignalement.setStyle(styleActif);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });
        boutonDeconnexion.setOnAction(e -> onDeconnexion());
        if (boutonNouveauSignalement != null) {
            boutonNouveauSignalement.setOnAction(e -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/DepotSignalementView.fxml"));
                    Parent root = loader.load();
                    SignalementController ctrl = loader.getController();
                    ctrl.setCitoyenConnecteId(citoyen.getId());
                    ctrl.setOnSignalementAjoute(this::remplirVue);
                    Stage fenetre = new Stage();
                    fenetre.setTitle("Gabès Respire - Nouveau signalement");
                    fenetre.setScene(new Scene(root));
                    fenetre.show();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        }

        remplirVue();
    }

    // remplit les compteurs et la liste
    private void remplirVue() {
        labelBienvenue.setText("Bienvenue, " + citoyen.getPrenom());

        List<Signalement> liste = GestionnaireSignalement.getInstance()
                .getSignalementsParCitoyen(citoyen.getId());
        int nouveaux = 0, enCours = 0, traites = 0, rejetes = 0;
        for (Signalement s : liste) {
            switch (s.getStatut()) {
                case NOUVEAU:  nouveaux++; break;
                case EN_COURS: enCours++;  break;
                case TRAITE:   traites++;  break;
                case REJETE:   rejetes++;  break;
            }
        }
        labelNouveaux.setText(String.valueOf(nouveaux));
        labelEnCours.setText(String.valueOf(enCours));
        labelTraites.setText(String.valueOf(traites));
        labelRejetes.setText(String.valueOf(rejetes));
        labelTotal.setText(liste.isEmpty()
                ? "Vous n'avez encore déposé aucun signalement."
                : "Vous avez déposé " + liste.size() + " signalement(s).");

        // les 5 plus récents (le dernier ajouté en premier)
        listeRecents.getItems().clear();
        for (int i = liste.size() - 1; i >= 0 && i >= liste.size() - 5; i--) {
            Signalement s = liste.get(i);
            listeRecents.getItems().add(s.getIdSignalement() + " · " + typeDe(s)
                    + " · " + s.getStatut() + " · " + s.getDescription());
        }
    }

    // type lisible d'un signalement
    //instanceof est un opérateur qui permet de vérifier si un objet est une instance d'une classe ou d'un constructeur et retourne un boolean
    private String typeDe(Signalement s) {
        if (s instanceof SignalementAir) return "Air";
        if (s instanceof SignalementMarin) return "Marin";
        if (s instanceof SignalementSecuriteAlimentaire) return "Sécurité alimentaire";
        return "Autre";
    }

    private void onNotifications() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/notifications.fxml"));
            Parent racine = loader.load();   // fx:controller est dans son FXML : pas de setController
            Stage fenetre = new Stage();
            fenetre.initOwner(stage);
            fenetre.setTitle("Gabès Respire - Notifications");
            fenetre.setScene(new Scene(racine, 900, 650));
            fenetre.show();
        } catch (IOException e) {
            labelTotal.setText("Impossible d'ouvrir les notifications.");
        }
    }

    private void onDeconnexion() {
        citoyen.seDeconnecter();
        connexionController.afficher(stage);
    }
}
