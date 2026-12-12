package views;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Lanceur de test : ouvre uniquement l'écran des archives,
 * sans toucher au Main.java partagé.
 */
public class LancerArchives extends Application {

    @Override
    public void start(Stage fenetre) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/archives.fxml"));
        fenetre.setScene(new Scene(loader.load(), 1250, 820));
        fenetre.setTitle("Gabès Respire - Archives");
        fenetre.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}