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
import models.GestionnaireAcces;
import models.TacheDeDouis.Notification;
import models.Utilisateur;
import services.TacheDeDouis.NotificationService;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class NotificationController {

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

    private final NotificationService service = NotificationService.getInstance();
    private static final Set<String> utilisateursInitialises = new HashSet<>();

    private String idUtilisateur = "U1";
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale.FRENCH);

    @FXML
    public void initialize() {
        colEtat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isEstLue() ? "Lue" : "● Non lue"));
        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitre()));
        colMessage.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMessage()));
        colRecu.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateEnvoi() == null ? "-" : c.getValue().getDateEnvoi().format(format)));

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

        tableNotifications.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancienne, selectionnee) -> afficherDetail(selectionnee));

        comboFiltre.setItems(FXCollections.observableArrayList("Toutes", "Non lues", "Lues"));
        comboFiltre.setValue("Toutes");
        comboFiltre.setOnAction(e -> rafraichir());

        Utilisateur connecte = GestionnaireAcces.getUtilisateurConnecte();
        if (connecte != null && connecte.getId() != null) {
            setIdUtilisateur(connecte.getId());
        } else {
            initialiserDemoSiVide(idUtilisateur);
            rafraichir();
        }
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        if (utilisateur != null && utilisateur.getId() != null) {
            setIdUtilisateur(utilisateur.getId());
        }
    }

    public void setIdUtilisateur(String id) {
        this.idUtilisateur = id;
        initialiserDemoSiVide(id);
        rafraichir();
    }

    @FXML
    private void onMarquerLue() {
        Notification n = tableNotifications.getSelectionModel().getSelectedItem();
        if (n != null) {
            n.marquerCommeLue();
            rafraichir();
        }
    }

    @FXML
    private void onToutMarquerLu() {
        service.marquerToutesCommeLues(idUtilisateur);
        rafraichir();
    }

    private void initialiserDemoSiVide(String idUser) {
        if (utilisateursInitialises.contains(idUser) || !service.getPourUtilisateur(idUser).isEmpty()) {
            return;
        }
        utilisateursInitialises.add(idUser);

        service.envoyer(new Notification("N1-" + idUser, idUser,
                "Notification destinée à " + idUser,
                "Nouvelle activité enregistrée sur un dossier relevant de votre rôle (" + idUser + ")."));

        Notification dejaLue = new Notification("N2-" + idUser, idUser,
                "Synchronisation espace (" + idUser + ")",
                "Votre boîte de réception affiche uniquement vos notifications personnelles.");
        service.envoyer(dejaLue);
        dejaLue.marquerCommeLue();
    }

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

    private void afficherDetail(Notification n) {
        if (n == null) {
            labelDetailTitre.setText("Sélectionnez une notification pour la lire.");
            labelDetailMessage.setText("");
            labelDetailDate.setText("");
            boutonMarquerLue.setDisable(true);
        } else {
            labelDetailTitre.setText(n.getTitre());
            labelDetailMessage.setText(n.getMessage());
            labelDetailDate.setText(n.getDateEnvoi() == null
                    ? ""
                    : "Reçu le " + n.getDateEnvoi().format(format));
            boutonMarquerLue.setDisable(n.isEstLue());
        }
    }
}