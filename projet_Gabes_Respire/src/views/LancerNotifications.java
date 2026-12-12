package views;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Lanceur de test : ouvre uniquement l'écran des notifications,
 * sans toucher au Main.java partagé.
 */
public class LancerNotifications extends Application {

    @Override
    public void start(Stage fenetre) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/notifications.fxml"));
        fenetre.setScene(new Scene(loader.load(), 1000, 700));
        fenetre.setTitle("Gabès Respire - Notifications");
        fenetre.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}