package projet_Gabes_Respire;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class TestSignalementApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Charge le fichier FXML de dépôt, crée tous les composants visuels et lie le contrôleur
        Parent root = FXMLLoader.load(getClass().getResource("/views/ListeSignalementsView.fxml"));
        //
        stage.setTitle("Gabès Respire - Déposer un signalement");
        // Place l'interface chargée (root) dans une Scene et l'attache à la fenêtre (stage)
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        // Démarre le moteur JavaFX et appelle automatiquement la méthode start()
        launch(args);
    }
}
