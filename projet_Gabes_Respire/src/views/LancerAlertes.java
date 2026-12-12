package views;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Lanceur de test : ouvre uniquement l'écran des alertes,
 * sans toucher au Main.java partagé.
 */
public class LancerAlertes extends Application {

    @Override
    public void start(Stage fenetre) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/alertes.fxml"));
        fenetre.setScene(new Scene(loader.load(), 1250, 760));
        fenetre.setTitle("Gabès Respire - Alertes");
        fenetre.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}