package controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import models.TacheDeDouis.Alerte;
import models.TacheDeRanim.StatutValidation;
import services.TacheDeDouis.AlerteService;
import services.TacheDeDouis.NotificationService;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Contrôleur de l'écran "Alertes environnementales".
 * Il relie l'écran (alertes.fxml) à l'AlerteService.
 * Les règles métier (pas de diffusion sans validation...) sont dans Alerte et AlerteService :
 * ici, on affiche, on lit les champs et on transmet les clics.
 */
public class AlerteController {

    // ---------- Éléments de l'écran (même nom que les fx:id du FXML) ----------
    @FXML private TextField champTitre;
    @FXML private TextField champZone;
    @FXML private TextArea champMessage;
    @FXML private TextField champDestinataires;
    @FXML private Label labelInfo;
    @FXML private Label labelCompteur;
    @FXML private Label labelDetailTitre;
    @FXML private Label labelDetailMeta;
    @FXML private Label labelDetailMessage;
    @FXML private Label labelDetailMotif;
    @FXML private ComboBox<String> comboFiltre;
    @FXML private TableView<Alerte> tableAlertes;
    @FXML private TableColumn<Alerte, String> colReference;
    @FXML private TableColumn<Alerte, String> colTitre;
    @FXML private TableColumn<Alerte, String> colZone;
    @FXML private TableColumn<Alerte, String> colStatut;
    @FXML private TableColumn<Alerte, String> colDate;
    @FXML private Button boutonValider;
    @FXML private Button boutonRefuser;
    @FXML private Button boutonDiffuser;

    // ---------- Services ----------
    // Le même NotificationService est donné à l'AlerteService : les alertes diffusées créent des notifications
    private final NotificationService notificationService = new NotificationService();
    private final AlerteService service = new AlerteService(notificationService);

    // Format de date affiché : "12 déc. · 18:45"
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale.FRENCH);

    // ---------- Initialisation : appelée automatiquement quand l'écran se charge ----------
    @FXML
    public void initialize() {

        // Contenu de chaque colonne
        colReference.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdAlerte()));
        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitre()));
        colZone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getZoneConcernee()));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(libelleStatut(c.getValue())));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateCreation().format(format)));

        // Colonne "Statut" : une couleur selon le texte (styles définis dans gabes.css)
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String texte, boolean vide) {
                super.updateItem(texte, vide);
                getStyleClass().removeAll("statut-attente", "statut-validee", "statut-refusee", "statut-diffusee");
                if (vide || texte == null) {
                    setText(null);
                    return;
                }
                setText(texte);
                switch (texte) {
                    case "En attente" -> getStyleClass().add("statut-attente");
                    case "Validée" -> getStyleClass().add("statut-validee");
                    case "Refusée" -> getStyleClass().add("statut-refusee");
                    case "Diffusée" -> getStyleClass().add("statut-diffusee");
                    default -> { }
                }
            }
        });

        // Quand on sélectionne une ligne, on affiche son détail
        tableAlertes.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancienne, selectionnee) -> afficherDetail(selectionnee));

        // Filtre par statut
        comboFiltre.setItems(FXCollections.observableArrayList(
                "Toutes", "En attente", "Validée", "Refusée", "Diffusée"));
        comboFiltre.setValue("Toutes");
        comboFiltre.setOnAction(e -> rafraichir());

        chargerDonneesDeTest();
        rafraichir();
    }

    // ---------- Actions des boutons ----------

    // Bouton "Créer l'alerte"
    @FXML
    private void onCreer() {
        if (champZone.getText() == null || champZone.getText().isBlank()) {
            afficherInfo("La zone concernée est obligatoire.", false);
            return;
        }
        try {
            // Le titre et le message vides sont refusés par la classe Alerte (IllegalArgumentException)
            Alerte a = service.creer(champTitre.getText(), champMessage.getText(), champZone.getText().trim());
            champTitre.clear();
            champZone.clear();
            champMessage.clear();
            comboFiltre.setValue("Toutes");
            rafraichir();
            tableAlertes.getSelectionModel().select(a);
            afficherInfo("Alerte " + a.getIdAlerte() + " créée, en attente de validation.", true);
        } catch (IllegalArgumentException e) {
            afficherInfo(e.getMessage(), false);
        }
    }

    // Bouton "Valider"
    @FXML
    private void onValider() {
        Alerte a = tableAlertes.getSelectionModel().getSelectedItem();
        if (a == null) {
            return;
        }
        try {
            // Le service accepte tout objet Validable (polymorphisme)
            service.traiterValidation(a, true, null);
            rafraichir();
            afficherInfo("Alerte " + a.getIdAlerte() + " validée. Elle peut être diffusée.", true);
        } catch (IllegalStateException e) {
            afficherInfo(e.getMessage(), false);
        }
    }

    // Bouton "Refuser" : demande un motif dans une petite fenêtre
    @FXML
    private void onRefuser() {
        Alerte a = tableAlertes.getSelectionModel().getSelectedItem();
        if (a == null) {
            return;
        }
        TextInputDialog dialogue = new TextInputDialog();
        dialogue.setTitle("Refuser l'alerte");
        dialogue.setHeaderText("Motif du refus (obligatoire)");
        dialogue.setContentText("Motif :");
        dialogue.showAndWait().ifPresent(motif -> {
            if (motif.isBlank()) {
                afficherInfo("Le motif du refus est obligatoire.", false);
                return;
            }
            try {
                service.traiterValidation(a, false, motif.trim());
                rafraichir();
                afficherInfo("Alerte " + a.getIdAlerte() + " refusée. Elle ne sera pas diffusée.", true);
            } catch (IllegalStateException e) {
                afficherInfo(e.getMessage(), false);
            }
        });
    }

    // Bouton "Diffuser" : envoie une notification à chaque destinataire saisi
    @FXML
    private void onDiffuser() {
        Alerte a = tableAlertes.getSelectionModel().getSelectedItem();
        if (a == null) {
            return;
        }
        List<String> destinataires = lireDestinataires();
        try {
            // La règle "validation obligatoire" est vérifiée par Alerte.diffuserAlerte()
            service.diffuser(a, destinataires);
            rafraichir();
            afficherInfo("Alerte " + a.getIdAlerte() + " diffusée à " + destinataires.size()
                    + " destinataire(s).", true);
        } catch (IllegalStateException | IllegalArgumentException e) {
            afficherInfo(e.getMessage(), false);
        }
    }

    // ---------- Méthodes internes ----------

    // Texte du statut affiché dans le tableau
    private String libelleStatut(Alerte a) {
        if (service.estDiffusee(a)) {
            return "Diffusée";
        }
        if (a.getStatutValidation() == StatutValidation.Validee) {
            return "Validée";
        }
        if (a.getStatutValidation() == StatutValidation.Rejetee) {
            return "Refusée";
        }
        return "En attente";
    }

    // Transforme "U1, U2 ,U3" en liste ["U1", "U2", "U3"] (en ignorant les vides)
    private List<String> lireDestinataires() {
        List<String> liste = new ArrayList<>();
        String saisie = champDestinataires.getText();
        if (saisie != null) {
            for (String morceau : saisie.split(",")) {
                if (!morceau.isBlank()) {
                    liste.add(morceau.trim());
                }
            }
        }
        return liste;
    }

    // Recharge le tableau selon le filtre, en gardant la sélection si possible
    private void rafraichir() {
        Alerte selection = tableAlertes.getSelectionModel().getSelectedItem();
        String idSelection = (selection == null) ? null : selection.getIdAlerte();

        String filtre = comboFiltre.getValue();
        List<Alerte> affichees = new ArrayList<>();
        for (Alerte a : service.getAlertes()) {
            if ("Toutes".equals(filtre) || libelleStatut(a).equals(filtre)) {
                affichees.add(a);
            }
        }
        tableAlertes.setItems(FXCollections.observableArrayList(affichees));
        tableAlertes.refresh();
        labelCompteur.setText(affichees.size() + (affichees.size() > 1 ? " alertes" : " alerte"));

        // On resélectionne l'alerte qui l'était avant le rechargement
        boolean retrouvee = false;
        if (idSelection != null) {
            for (Alerte a : affichees) {
                if (a.getIdAlerte().equals(idSelection)) {
                    tableAlertes.getSelectionModel().select(a);
                    retrouvee = true;
                }
            }
        }
        if (!retrouvee) {
            afficherDetail(null);
        } else {
            afficherDetail(tableAlertes.getSelectionModel().getSelectedItem());
        }
    }

    // Affiche le détail de l'alerte choisie et active seulement les boutons permis
    private void afficherDetail(Alerte a) {
        if (a == null) {
            labelDetailTitre.setText("Sélectionnez une alerte pour la consulter.");
            labelDetailMeta.setText("");
            labelDetailMessage.setText("");
            labelDetailMotif.setText("");
            boutonValider.setDisable(true);
            boutonRefuser.setDisable(true);
            boutonDiffuser.setDisable(true);
            return;
        }
        labelDetailTitre.setText(a.getIdAlerte() + " · " + a.getTitre());
        labelDetailMeta.setText("Zone : " + a.getZoneConcernee()
                + "  ·  Créée le " + a.getDateCreation().format(format)
                + "  ·  Statut : " + libelleStatut(a));
        labelDetailMessage.setText(a.getMessage());
        labelDetailMotif.setText(a.getMotifRefus() == null ? "" : "Motif du refus : " + a.getMotifRefus());

        boolean enAttente = a.getStatutValidation() == StatutValidation.En_Attente;
        boolean diffusable = a.getStatutValidation() == StatutValidation.Validee && !service.estDiffusee(a);
        boutonValider.setDisable(!enAttente);
        boutonRefuser.setDisable(!enAttente);
        boutonDiffuser.setDisable(!diffusable);
    }

    // Message de retour sous le formulaire : vert si réussi, rouge si refusé
    private void afficherInfo(String message, boolean succes) {
        labelInfo.setText(message);
        labelInfo.getStyleClass().removeAll("info-ok", "info-erreur");
        labelInfo.getStyleClass().add(succes ? "info-ok" : "info-erreur");
    }

    // Données fictives pour tester l'écran
    private void chargerDonneesDeTest() {
        service.creer("Fumée dense", "Fumée épaisse signalée près de la zone industrielle. Restez à l'intérieur.", "Gabès Sud");

        Alerte validee = service.creer("Pollution marine", "Rejet suspect observé en mer. Évitez la baignade.", "Golfe de Gabès");
        service.traiterValidation(validee, true, null);

        Alerte diffusee = service.creer("Odeur de gaz", "Odeur forte de gaz dans le quartier. Aérez et évitez toute flamme.", "Gabès Nord");
        service.traiterValidation(diffusee, true, null);
        service.diffuser(diffusee, List.of("U1", "U2"));

        Alerte refusee = service.creer("Eau trouble", "Eau d'irrigation trouble signalée.", "Oasis de Chenini");
        service.traiterValidation(refusee, false, "Informations insuffisantes");
    }
}