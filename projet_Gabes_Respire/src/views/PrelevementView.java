package views;
//l escran du formulaire de prelevement il lit ce que l user saisit appelle PrelevementController.creer(...)puis affiche lhistorique
import controllers.PrelevementController;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import models.Incident;
import models.TacheDeRanim.Prelevement;
import services.LaboratoireService;

public class PrelevementView
{

    private VBox root;                       // conteneur principal de la page
    private TextField champId;
    private TextField champType;
    private TextField champDescription;
    private ListView<Prelevement> liste;     // historique rechargé depuis le service a chaque ouverture

    private PrelevementController controller;
    private LaboratoireService service;
    private Incident incident;

    public PrelevementView(PrelevementController controller, LaboratoireService service, Incident incident)
    {
        this.controller = controller;
        this.service = service;
        this.incident = incident;

        champId = new TextField();
        Theme.champ(champId);
        champId.setPromptText("Identifiant (ex. PR1)");
        champType = new TextField();
        Theme.champ(champType);
        champType.setPromptText("Type d'échantillon (eau, air, aliment...)");
        champDescription = new TextField();
        Theme.champ(champDescription);
        champDescription.setPromptText("Description (facultatif)");

        Button bouton = new Button("Enregistrer le prélèvement");
        Theme.boutonPrincipal(bouton);
        bouton.setOnAction(e -> Messages.executer(this::ajouter));

        liste = new ListView<>();
        Theme.liste(liste);
        liste.setPrefHeight(380);

        VBox gauche = Theme.carte("Historique des prélèvements", liste);
        VBox droite = Theme.carte("Nouveau prélèvement", champId, champType, champDescription, bouton);
        droite.setPrefWidth(320);

        root = new VBox(15,
                Theme.entete("GABÈS RESPIRE / ESPACE EXPERT", "Prélèvements",
                        "Enregistrez les échantillons pris sur le terrain pour l'incident " + incident.getIdIncident()),
                Theme.colonnes(gauche, droite));
        root.setPadding(new Insets(20));
        Theme.page(root);
        actualiser();
    }

    private void ajouter()
    {
        Prelevement p = controller.creer(incident, champId.getText(), champType.getText(), champDescription.getText());
        if (p == null)
        {
            Messages.erreur("Incident résolu : prélèvement refusé");
            return;
        }
        champId.clear();
        champType.clear();
        champDescription.clear();
        actualiser();
    }

    public void actualiser()
    {
        liste.getItems().setAll(service.prelevementsDeIncident(incident.getIdIncident()));
    }

    public VBox getRoot()
    {
        return root;
    }
}
