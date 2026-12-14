package views;

import controllers.ConnexionController;
import controllers.EspaceCitoyenController;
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
			try {
				javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/views/ListeSignalementsView.fxml"));
				javafx.scene.Parent root = loader.load();

				controllers.ListeSignalementsController ctrl = loader.getController();
				ctrl.configurerUtilisateur(false, test.getId());

				stage.setTitle("Gabès Respire - Mes signalements");
				stage.setScene(new javafx.scene.Scene(root));
				stage.show();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public static void main(String[] args) {
		launch(args);
	}
}