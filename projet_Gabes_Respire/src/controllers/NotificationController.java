package controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import models.TacheDeDouis.Notification;
import services.TacheDeDouis.NotificationService;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Contrôleur de l'écran "Notifications".
 * Il relie l'écran (notifications.fxml) au NotificationService.
 * Aucune règle métier ici : on affiche, on filtre et on transmet les clics au service ou à la notification.
 */
public class NotificationController {

    // ---------- Éléments de l'écran (même nom que les fx:id du FXML) ----------
    @FXML private TableView<Notification> tableNotifications;
    @FXML private TableColumn<Notification, String> colEtat;
    @FXML private TableColumn<Notification, String> colTitre;
    @FXML private TableColumn<Notification, String> colMessage;
    @FXML private TableColumn<Notification, String> colRecu;
    @FXML private Label labelNonLues;
    @FXML private ComboBox<String> comboFiltre;
    @FXML private Label labelDetailTitre;
    @FXML private Label labelDetailMessage;
    @FXML private Label labelDetailDate;
    @FXML private Button boutonMarquerLue;

    // ---------- Données ----------
    private final NotificationService service = new NotificationService();

    // Utilisateur connecté : fictif pour l'instant, il viendra du module de connexion à l'intégration
    private  String idUtilisateur = "U1";

    // Format de date affiché : "5 déc. · 09:00"
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale.FRENCH);

    // ---------- Initialisation : appelée automatiquement quand l'écran se charge ----------
    @FXML
    public void initialize() {

        // Contenu de chaque colonne : une valeur texte tirée de la notification
        colEtat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isEstLue() ? "Lue" : "● Non lue"));
        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitre()));
        colMessage.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMessage()));
        colRecu.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateEnvoi() == null ? "-" : c.getValue().getDateEnvoi().format(format)));

        // Style des lignes non lues (texte vert et gras, défini dans gabes.css)
        tableNotifications.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Notification n, boolean vide) {
                super.updateItem(n, vide);
                getStyleClass().remove("non-lue");
                if (!vide && n != null && !n.isEstLue()) {
                    getStyleClass().add("non-lue");
                }
            }
        });

        // Quand on sélectionne une ligne, on affiche son détail
        tableNotifications.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancienne, selectionnee) -> afficherDetail(selectionnee));

        // Filtre : à chaque changement, on recharge la liste
        comboFiltre.setItems(FXCollections.observableArrayList("Toutes", "Non lues", "Lues"));
        comboFiltre.setValue("Toutes");
        comboFiltre.setOnAction(e -> rafraichir());

        chargerDonneesDeTest();
        rafraichir();
    }

    // ---------- Actions des boutons ----------

    // Bouton "Marquer comme lue" : agit sur la notification sélectionnée
    @FXML
    private void onMarquerLue() {
        Notification n = tableNotifications.getSelectionModel().getSelectedItem();
        if (n != null) {
            n.marquerCommeLue();
            rafraichir();
        }
    }

    // Bouton "Tout marquer comme lu"
    @FXML
    private void onToutMarquerLu() {
        service.marquerToutesCommeLues(idUtilisateur);
        rafraichir();
    }

    // ---------- Méthodes internes ----------

    public void setIdUtilisateur(String id) {
        this.idUtilisateur = id;
        rafraichir();
    }
    // Données fictives pour tester l'écran
    private void chargerDonneesDeTest() {
        service.envoyer(new Notification("N1", idUtilisateur,
                "Signalement reçu", "Votre signalement SG-0248 a été enregistré et sera vérifié par un agent."));
        service.envoyer(new Notification("N2", idUtilisateur,
                "Intervention planifiée", "Une visite de terrain est prévue demain à Gabès Sud."));
        service.envoyer(new Notification("N3", idUtilisateur,
                "Alerte : Fumée dense", "Restez à l'intérieur et fermez les fenêtres jusqu'à nouvel ordre."));
        Notification dejaLue = new Notification("N4", idUtilisateur,
                "Dossier clôturé", "Votre dossier SG-0239 est clôturé et archivé.");
        service.envoyer(dejaLue);
        dejaLue.marquerCommeLue();      // celle-ci est déjà lue
    }

    // Recharge le tableau selon le filtre choisi, puis met à jour la pastille
    private void rafraichir() {
        List<Notification> affichees = new ArrayList<>();
        String filtre = comboFiltre.getValue();
        for (Notification n : service.getPourUtilisateur(idUtilisateur)) {
            boolean garder = "Toutes".equals(filtre)
                    || ("Non lues".equals(filtre) && !n.isEstLue())
                    || ("Lues".equals(filtre) && n.isEstLue());
            if (garder) {
                affichees.add(n);
            }
        }
        tableNotifications.setItems(FXCollections.observableArrayList(affichees));
        tableNotifications.refresh();

        int nonLues = service.compterNonLues(idUtilisateur);
        labelNonLues.setText(nonLues + (nonLues > 1 ? " non lues" : " non lue"));
        afficherDetail(tableNotifications.getSelectionModel().getSelectedItem());
    }

    // Affiche le détail de la notification choisie (ou vide l'espace si aucune)
    private void afficherDetail(Notification n) {
        if (n == null) {
            labelDetailTitre.setText("Sélectionnez une notification pour la lire.");
            labelDetailMessage.setText("");
            labelDetailDate.setText("");
            boutonMarquerLue.setDisable(true);
            return;
        }
        labelDetailTitre.setText(n.getTitre());
        labelDetailMessage.setText(n.getMessage());
        labelDetailDate.setText("Reçue le " + (n.getDateEnvoi() == null ? "-" : n.getDateEnvoi().format(format)));
        boutonMarquerLue.setDisable(n.isEstLue());   // inutile si elle est déjà lue
    }
}