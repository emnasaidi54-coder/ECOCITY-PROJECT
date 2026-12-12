package views;

import controllers.AnalyseController;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import models.Expert;
import models.Incident;
import models.TacheDeRanim.AnalyseLaboratoire;
import models.TacheDeRanim.Prelevement;
import services.LaboratoireService;

import java.time.LocalDateTime;

public class AnalyseView
{

    private VBox root;
    private ComboBox<Prelevement> choixPrelevement;
    private TextField champId;
    private TextField champType;
    private TextField champLabo;
    private TextField champResultat;
    private TextField champUnite;
    private TextField champConclusion;
    private ListView<AnalyseLaboratoire> liste;

    private AnalyseController controller;
    private LaboratoireService service;
    private Incident incident;
    private Expert expert;                   // l'expert connecté

    public AnalyseView(AnalyseController controller, LaboratoireService service, Incident incident, Expert expert)
    {
        this.controller = controller;
        this.service = service;
        this.incident = incident;
        this.expert = expert;

        choixPrelevement = new ComboBox<>();
        Theme.combo(choixPrelevement);
        choixPrelevement.setPromptText("Choisir un prélèvement");
        champId = champ("Identifiant de l'analyse (ex. AN1)");
        champType = champ("Type d'analyse (ex. pH)");
        champLabo = champ("Laboratoire");
        Button boutonCreer = new Button("Créer l'analyse");
        Theme.boutonPrincipal(boutonCreer);
        boutonCreer.setOnAction(e -> Messages.executer(this::creer));

        champResultat = champ("Résultat (ex. 6.1)");
        champUnite = champ("Unité (ex. pH, mg/L)");
        Button boutonResultat = new Button("Enregistrer le résultat");
        Theme.boutonSecondaire(boutonResultat);
        boutonResultat.setOnAction(e -> Messages.executer(this::enregistrerResultat));

        champConclusion = champ("Conclusion de l'expert");
        Button boutonValider = new Button("Valider l'analyse");
        Theme.boutonPrincipal(boutonValider);
        boutonValider.setOnAction(e -> Messages.executer(this::valider));
        Button boutonRejeter = new Button("Rejeter l'analyse");
        Theme.boutonSecondaire(boutonRejeter);
        boutonRejeter.setOnAction(e -> Messages.executer(this::rejeter));

        liste = new ListView<>();
        Theme.liste(liste);
        liste.setPrefHeight(250);

        VBox gauche = Theme.carte("Analyses de l'incident", liste);
        VBox droite = new VBox(12,
                Theme.carte("Nouvelle analyse", choixPrelevement, champId, champType, champLabo, boutonCreer),
                Theme.carte("Résultat et validation", champResultat, champUnite, boutonResultat,
                        champConclusion, boutonValider, boutonRejeter));
        droite.setPrefWidth(330);

        root = new VBox(15,
                Theme.entete("GABÈS RESPIRE / ESPACE EXPERT", "Analyses de laboratoire",
                        "Créez les analyses, saisissez leurs résultats puis validez-les."),
                Theme.colonnes(gauche, droite));
        root.setPadding(new Insets(20));
        Theme.page(root);
        actualiser();
    }


    private TextField champ(String aide)
    {
        TextField t = new TextField();
        Theme.champ(t);
        t.setPromptText(aide);
        return t;
    }

    private void creer()
    {
        Prelevement p = choixPrelevement.getValue();
        if (p == null)
        {
            Messages.erreur("Choisissez d'abord un prélèvement");
            return;
        }
        AnalyseLaboratoire a = new AnalyseLaboratoire(champId.getText(), champType.getText(),
                LocalDateTime.now(), champLabo.getText());
        controller.ajouterAnalyse(incident, p.getIdPrelevement(), a);
        champId.clear();
        champType.clear();
        champLabo.clear();
        actualiser();
    }

    private AnalyseLaboratoire choisie()
    {
        AnalyseLaboratoire a = liste.getSelectionModel().getSelectedItem();
        if (a == null)
        {
            Messages.erreur("Sélectionnez une analyse dans la liste");
        }
        return a;
    }

    private void enregistrerResultat()
    {
        AnalyseLaboratoire a = choisie();
        if (a == null) return;
        controller.enregistrerResultat(incident, a.getIdAnalyse(), champResultat.getText(), champUnite.getText());
        champResultat.clear();
        champUnite.clear();
        liste.refresh();
    }

    private void valider()
    {
        AnalyseLaboratoire a = choisie();
        if (a == null) return;
        controller.validerAnalyse(incident, a.getIdAnalyse(), expert, champConclusion.getText());
        champConclusion.clear();
        liste.refresh();
    }

    private void rejeter()
    {
        AnalyseLaboratoire a = choisie();
        if (a == null) return;
        controller.rejeterAnalyse(incident, a.getIdAnalyse());
        liste.refresh();
    }

    // Recharge tout depuis le service : l'historique est donc toujours retrouvé
    public void actualiser()
    {
        choixPrelevement.getItems().setAll(service.prelevementsDeIncident(incident.getIdIncident()));
        liste.getItems().setAll(service.analysesDeIncident(incident.getIdIncident()));
    }

    public VBox getRoot()
    {
        return root;
    }
}
