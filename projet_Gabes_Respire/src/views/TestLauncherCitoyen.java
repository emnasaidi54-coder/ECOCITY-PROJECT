package views;

import controllers.ConnexionController;
import controllers.EspaceCitoyenController;
import controllers.ListeSignalementsCitoyenController;
import javafx.application.Application;
import javafx.stage.Stage;
import models.Citoyen;

public class TestLauncherCitoyen extends Application {

	// Écran de départ pour tester :
	//   "CONNEXION"  : parcours complet, commence par la connexion
	//   "ACCUEIL"    : ouvre directement l'accueil du compte test
	//   "signalement" : ouvre directement « Mes signalements »
	private static final String DEPART = "CONNEXION";

	@Override
	public void start(Stage stage) {
		ConnexionController connexion = new ConnexionController();

		if (DEPART.equals("CONNEXION")) {
			connexion.afficher(stage);
			return;
		}

		// compte test : test@gabes.tn (ses signalements de démonstration sont créés dans ConnexionController)
		Citoyen test = connexion.getCitoyens().get(0);
		test.seConnecter(test.getEmail(), "Test1234");

		if (DEPART.equals("ACCUEIL")) {
			new EspaceCitoyenController(stage, connexion, test).afficher();
		} else {
			new ListeSignalementsCitoyenController(stage, connexion, test).afficher();
		}
	}

	public static void main(String[] args) {
		launch(args);
	}
}