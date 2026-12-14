package controllers;

import controllers.ConnexionController;
import controllers.EspaceCitoyenController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.*;

public class ChoixEspaceController {

    private final ConnexionController connexion;

    public ChoixEspaceController(ConnexionController connexion) {
        this.connexion = connexion;
    }

    public void afficher(Stage stage) {

        VBox root = new VBox(25);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(35));

        root.setStyle(
                "-fx-background-color: #F2E4D2;" +
                        "-fx-font-family: 'Segoe UI', Arial;"
        );

        Label titre = new Label(
                "Choisissez votre espace de démonstration"
        );

        titre.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #24354A;"
        );

        Label sousTitre = new Label(
                "Quatre rôles pour signaler, traiter et suivre les observations à Gabès."
        );

        sousTitre.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: #555555;"
        );

        Button btnCitoyen = creerBouton("Citoyen");
        Button btnAgent = creerBouton("Agent");
        Button btnExpert = creerBouton("Expert");
        Button btnAdmin = creerBouton("Administrateur");

        // Espace citoyen
        btnCitoyen.setOnAction(e -> {
            try {
                Citoyen citoyen = connexion.getCitoyens().get(0);

                citoyen.seConnecter(
                        citoyen.getEmail(),
                        "Test1234"
                );

                new EspaceCitoyenController(
                        stage, connexion, citoyen
                ).afficher();

            } catch (Exception ex) {
                afficherErreur(ex);
            }
        });

        // Espace agent
        btnAgent.setOnAction(e -> ouvrirEspace(
                stage,
                new AgentIntervenant(
                        "AG-01", "Trabelsi", "Salma",
                        "salma.trabelsi@gabes-respire.tn",
                        "agent123", "+216 55 111 222",
                        "Qualité de l'air"
                ),
                "ESPACE_AGENT",
                "/views/EspaceAgentView.fxml"
        ));

        // Espace expert
        btnExpert.setOnAction(e -> ouvrirEspace(
                stage,
                new Expert(
                        "EXP-01", "Mansour", "Nabil",
                        "nabil.mansour@gabes-respire.tn",
                        "expert123", "+216 55 333 444",
                        "Chimie environnementale"
                ),
                "ESPACE_EXPERT",
                "/views/EspaceExpertView.fxml"
        ));

        // Espace administrateur
        btnAdmin.setOnAction(e -> ouvrirEspace(
                stage,
                new Administrateur(
                        "ADM-01", "Ben Youssef", "Leila",
                        "leila.admin@gabes-respire.tn",
                        "admin123", "+216 55 999 000",
                        "SUPER_ADMIN"
                ),
                "ESPACE_ADMIN",
                "/views/EspaceAdminView.fxml"
        ));

        root.getChildren().addAll(
                titre, sousTitre,
                btnCitoyen, btnAgent, btnExpert, btnAdmin
        );

        stage.setTitle("Gabès Respire - Choix de l'espace");
        stage.setScene(new Scene(root, 693, 480));
        stage.show();
    }

    private Button creerBouton(String texte) {
        Button btn = new Button(texte);

        btn.setMaxWidth(340);
        btn.setPrefHeight(48);

        btn.setStyle(
                "-fx-background-color: white;" +
                        "-fx-text-fill: #202B40;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 2;" +
                        "-fx-cursor: hand;"
        );

        return btn;
    }

    private void ouvrirEspace(
            Stage stage,
            Utilisateur utilisateur,
            String espace,
            String cheminFxml
    ) {
        try {
            utilisateur.seConnecter(
                    utilisateur.getEmail(),
                    espace.equals("ESPACE_AGENT") ? "agent123" :
                            espace.equals("ESPACE_EXPERT") ? "expert123" :
                                    "admin123"
            );

            GestionnaireAcces.ouvrirSession(utilisateur);
            GestionnaireAcces.verifierAutorisation(espace);

            javafx.fxml.FXMLLoader loader =
                    new javafx.fxml.FXMLLoader(
                            getClass().getResource(cheminFxml)
                    );

            javafx.scene.Parent root = loader.load();

            stage.setTitle("Gabès Respire - " + espace);
            stage.setScene(new Scene(root, 1000, 700));
            stage.show();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    private void afficherErreur(Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText("Impossible d'ouvrir cet espace");
        alert.setContentText(ex.getMessage());
        alert.showAndWait();

        ex.printStackTrace();
    }
}
