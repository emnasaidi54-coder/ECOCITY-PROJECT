
package projet_Gabes_Respire;

import controllers.ConnexionController;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

	@Override
	public void start(Stage stage) {

		ConnexionController connexion = new ConnexionController();

		connexion.afficher(stage);
	}

	public static void main(String[] args) {
		launch(args);
	}
}
