
package projet_Gabes_Respire_Main;

import controllers.ConnexionController;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application //Application est la classe de base de toute application JavaFX
{

	@Override
	public void start(Stage stage) {

		ConnexionController connexion = new ConnexionController();

		connexion.afficher(stage);
	}

	public static void main(String[] args) {
		launch(args);
	}
}

/*RM : les comptes de test par defaut
Citoyen	test@gabes.tn	Test1234
Agent	salma.trabelsi@gabes-respire.tn	agent123
Expert	nabil.mansour@gabes-respire.tn	expert123
Administrateur	leila.admin@gabes-respire.tn	admin123
 */
