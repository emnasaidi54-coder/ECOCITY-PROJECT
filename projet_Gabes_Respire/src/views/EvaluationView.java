package views;

import controllers.EvaluationRisqueController;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import models.Expert;
import models.Incident;
import models.TacheDeDouis.Alerte;
import models.TacheDeRanim.AnalyseLaboratoire;
import models.TacheDeRanim.EvaluerRisque;
import models.TacheDeRanim.NiveauRisque;
import services.LaboratoireService;

import java.util.ArrayList;

public class EvaluationView
{

    private VBox root;
    private ListView<AnalyseLaboratoire> listeAnalyses;   // analyses validées pas encore évaluées
    private TextField champId;
    private ComboBox<NiveauRisque> choixNiveau;
    private TextField champJustification;
    private TextField champRecommandation;
    private ListView<EvaluerRisque> liste;

    private EvaluationRisqueController controller;
    private LaboratoireService service;
    private Incident incident;
    private Expert expert;

    public EvaluationView(EvaluationRisqueController controller, LaboratoireService service, Incident incident, Expert expert)
    {
        this.controller = controller;
        this.service = service;
        this.incident = incident;
        this.expert = expert;

        // L'expert choisit ici la ou les analyses sur lesquelles il base son évaluation
        listeAnalyses = new ListView<>();
        Theme.liste(listeAnalyses);
        listeAnalyses.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        listeAnalyses.setPrefHeight(110);
        Label aide = new Label("Analyses validées à évaluer (Ctrl + clic pour en choisir plusieurs)");
        Theme.etiquette(aide);

        champId = new TextField();
        Theme.champ(champId);
        champId.setPromptText("Identifiant (ex. EV1)");
        choixNiveau = new ComboBox<>();
        Theme.combo(choixNiveau);
        choixNiveau.getItems().addAll(NiveauRisque.values());
        choixNiveau.setPromptText("Niveau de risque");
        champJustification = new TextField();
        Theme.champ(champJustification);
        champJustification.setPromptText("Justification");
        champRecommandation = new TextField();
        Theme.champ(champRecommandation);
        champRecommandation.setPromptText("Recommandation");

        Button boutonCreer = new Button("Créer l'évaluation");
        Theme.boutonPrincipal(boutonCreer);
        boutonCreer.setOnAction(e -> Messages.executer(this::creer));
        Button boutonModifier = new Button("Modifier la sélection");
        Theme.boutonSecondaire(boutonModifier);
        boutonModifier.setOnAction(e -> Messages.executer(this::modifier));
        Button boutonValider = new Button("Valider la sélection");
        Theme.boutonPrincipal(boutonValider);
        boutonValider.setOnAction(e -> Messages.executer(this::valider));

        liste = new ListView<>();
        Theme.liste(liste);
        liste.setPrefHeight(250);

        VBox gauche = Theme.carte("Évaluations de l'incident", liste);
        VBox droite = new VBox(12,
                Theme.carte("Nouvelle évaluation", aide, listeAnalyses, champId, choixNiveau,
                        champJustification, champRecommandation, boutonCreer),
                Theme.carte("Actions sur la sélection", boutonModifier, boutonValider));
        droite.setPrefWidth(330);

        root = new VBox(15,
                Theme.entete("GABÈS RESPIRE / ESPACE EXPERT", "Évaluation du risque",
                        "L'évaluation s'appuie uniquement sur des analyses validées."),
                Theme.colonnes(gauche, droite));
        root.setPadding(new Insets(20));
        Theme.page(root);
        actualiser();
    }

    private void creer()
    {
        controller.creer(incident, expert, champId.getText(), choixNiveau.getValue(),
                champJustification.getText(), champRecommandation.getText(),
                new ArrayList<>(listeAnalyses.getSelectionModel().getSelectedItems()));
        viderChamps();
        actualiser();
    }

    private void viderChamps()
    {
        champId.clear();
        champJustification.clear();
        champRecommandation.clear();
        choixNiveau.setValue(null);
    }

    private EvaluerRisque choisie()
    {
        EvaluerRisque e = liste.getSelectionModel().getSelectedItem();
        if (e == null) {
            Messages.erreur("Sélectionnez une évaluation dans la liste");
        }
        return e;
    }

    private void modifier()
    {
        EvaluerRisque e = choisie();
        if (e == null) return;
        controller.modifier(incident, e.getIdEvaluation(), choixNiveau.getValue(),
                champJustification.getText(), champRecommandation.getText());
        viderChamps();
        liste.refresh();
    }

    private void valider()
    {
        EvaluerRisque e = choisie();
        if (e == null) return;
        Alerte alerte = controller.valider(incident, e.getIdEvaluation());
        liste.refresh();
        if (alerte != null) {
            Messages.info("Une alerte a été préparée (en attente de validation) :\n" + alerte);
        }
    }

    public void actualiser()
    {
        listeAnalyses.getItems().setAll(controller.analysesDisponibles(incident));
        liste.getItems().setAll(service.evaluationsDeIncident(incident.getIdIncident()));
    }

    public VBox getRoot()
    {
        return root;
    }
}
