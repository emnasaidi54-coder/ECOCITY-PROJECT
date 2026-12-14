/**
package projet_Gabes_Respire;

import controllers.ListeSignalementsController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class TestSignalementApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ListeSignalementsView.fxml"));
            Parent root = loader.load();

            // Récupère le contrôleur pour choisir le rôle à tester :
            // false = Mode Citoyen (ne peut pas changer le statut)
            // true  = Mode Admin / Agent (peut changer le statut dans l'écran Détail)
            ListeSignalementsController controller = loader.getController();
            controller.setModeAdmin(false); // Mets false pour tester la vue Citoyen !

            primaryStage.setTitle("Gabès Respire - Test Module Signalements");
            primaryStage.setScene(new Scene(root));
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}**/