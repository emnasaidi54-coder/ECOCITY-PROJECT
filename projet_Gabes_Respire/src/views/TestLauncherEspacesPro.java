package views;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Administrateur;
import models.AgentIntervenant;
import models.Expert;
import models.GestionnaireAcces;
import models.Utilisateur;

public class TestLauncherEspacesPro extends Application {

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox(14);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #F7F3EA; -fx-font-family: 'Segoe UI', Arial, sans-serif;");

        Label badge = new Label("GABÈS RESPIRE · ESPACES PROFESSIONNELS");
        badge.setStyle("-fx-background-color: #E6F2EE; -fx-text-fill: #0E6B50; -fx-font-weight: bold; -fx-padding: 5 12 5 12; -fx-background-radius: 8;");

        Label titre = new Label("Choisissez votre espace de démonstration");
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1E2421;");

        Button btnAgent = creerBoutonEspace("Espace Agent Intervenant", "#0E6B50", "#FFFFFF");
        Button btnExpert = creerBoutonEspace("Espace Expert & Laboratoire", "#0E6B50", "#FFFFFF");
        Button btnAdmin = creerBoutonEspace("Espace Administration", "#E8A838", "#1E2421");

        btnAgent.setOnAction(e -> {
            AgentIntervenant agent = new AgentIntervenant(
                    "AG-01", "Trabelsi", "Salma", "salma.trabelsi@gabes-respire.tn",
                    "agent123", "+216 55 111 222", "Qualité de l'air");
            agent.seConnecter("salma.trabelsi@gabes-respire.tn", "agent123");
            ouvrirEspaceAvecControle(agent, "ESPACE_AGENT", "/views/EspaceAgentView.fxml", "Gabès Respire — Espace Agent");
        });

        btnExpert.setOnAction(e -> {
            Expert expert = new Expert(
                    "EXP-01", "Mansour", "Nabil", "nabil.mansour@gabes-respire.tn",
                    "expert123", "+216 55 333 444", "Chimie environnementale");
            expert.seConnecter("nabil.mansour@gabes-respire.tn", "expert123");
            ouvrirEspaceAvecControle(expert, "ESPACE_EXPERT", "/views/EspaceExpertView.fxml", "Gabès Respire — Espace Expert");
        });

        btnAdmin.setOnAction(e -> {
            Administrateur admin = new Administrateur(
                    "ADM-01", "Ben Youssef", "Leila", "leila.admin@gabes-respire.tn",
                    "admin123", "+216 55 999 000", "SUPER_ADMIN");
            admin.seConnecter("leila.admin@gabes-respire.tn", "admin123");
            ouvrirEspaceAvecControle(admin, "ESPACE_ADMIN", "/views/EspaceAdminView.fxml", "Gabès Respire — Administration");
        });

        root.getChildren().addAll(badge, titre, btnAgent, btnExpert, btnAdmin);
        primaryStage.setTitle("Gabès Respire — Sélecteur d'espaces (Membre 3)");
        primaryStage.setScene(new Scene(root, 480, 340));
        primaryStage.show();
    }

    private void ouvrirEspaceAvecControle(Utilisateur utilisateur, String espaceCible, String cheminFxml, String titreFenetre) {
        try {
            GestionnaireAcces.ouvrirSession(utilisateur);
            GestionnaireAcces.verifierAutorisation(espaceCible);

            FXMLLoader loader = new FXMLLoader(getClass().getResource(cheminFxml));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(titreFenetre);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur ou Accès refusé");
            alert.setHeaderText("Impossible d'ouvrir " + espaceCible);
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }

    private Button creerBoutonEspace(String texte, String bg, String fg) {
        Button btn = new Button(texte);
        btn.setMaxWidth(320);
        btn.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg + "; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 12 20 12 20; -fx-background-radius: 10; -fx-cursor: hand;");
        return btn;
    }

    public static void main(String[] args) {
        launch(args);
    }
}