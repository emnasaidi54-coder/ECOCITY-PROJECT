package views;
import services.TacheDeDouis.AlerteService;
import services.TacheDeDouis.NotificationService;

import controllers.AnalyseController;
import controllers.EvaluationRisqueController;
import controllers.PrelevementController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import models.Expert;
import models.Incident;
import models.Signalement;
import models.SignalementMarin;
import services.LaboratoireFichier;
import services.LaboratoireService;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

public class TestTacheRanim extends Application {

    @Override
    public void start(Stage stage)
    {
        // Données fictives qui remplacent, pour l'instant, les modules des collègues
        Signalement signalement = new SignalementMarin("ID-001","S1", "Fumée noire près de l'usine",
                "Zone industrielle de Gabès", LocalDateTime.now(), LocalDateTime.now(), "Zone A");        Incident incident = new Incident(signalement, "Pollution confirmée");
        fixerIdIncident(incident, "INC-TEST-1");   // même incident à chaque lancement (voir la méthode)
        Expert expert = new Expert("E1", "Ben Salah", "Sami", "expert@gabes.tn", "hash", "22334455", "Eau");

        // Les données sont enregistrées dans ce fichier : on les retrouve au prochain lancement
        LaboratoireService service = LaboratoireFichier.ouvrir("donnees_labo.dat");
        new EvaluationRisqueController(service, new AlerteService(new NotificationService()));

        PrelevementView vuePrelevement = new PrelevementView(new PrelevementController(service), service, incident);
        AnalyseView vueAnalyse = new AnalyseView(new AnalyseController(service), service, incident, expert);
        EvaluationView vueEvaluation = new EvaluationView(new EvaluationRisqueController(service), service, incident, expert);

        Tab ongletPrelevement = new Tab("Prélèvements", vuePrelevement.getRoot());
        Tab ongletAnalyse = new Tab("Analyses", vueAnalyse.getRoot());
        Tab ongletEvaluation = new Tab("Évaluation", vueEvaluation.getRoot());
        // Quand on change d'onglet, on recharge les données
        ongletPrelevement.setOnSelectionChanged(e -> vuePrelevement.actualiser());
        ongletAnalyse.setOnSelectionChanged(e -> vueAnalyse.actualiser());
        ongletEvaluation.setOnSelectionChanged(e -> vueEvaluation.actualiser());

        TabPane onglets = new TabPane(ongletPrelevement, ongletAnalyse, ongletEvaluation);
        onglets.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        stage.setTitle("Gabès Respire - Espace expert");
        stage.setScene(new Scene(onglets, 1050, 780));
        stage.show();
    }

    private static void fixerIdIncident(Incident incident, String id) {
        try {
            Field champ = Incident.class.getDeclaredField("idIncident");
            champ.setAccessible(true);
            champ.set(incident, id);
        } catch (ReflectiveOperationException e) {
            System.out.println("Identifiant d'incident non fixé : " + e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
