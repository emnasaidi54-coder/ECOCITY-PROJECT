package controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import models.TacheDeDouis.Archive;
import services.TacheDeDouis.ArchiveService;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Contrôleur de l'écran "Archives".
 * Il relie l'écran (archives.fxml) à l'ArchiveService.
 * Les règles métier (un incident n'est archivé qu'une fois...) sont dans le service :
 * ici, on affiche, on filtre et on transmet les clics.
 */
public class ArchiveController {

    // Texte du filtre "aucun filtre"
    private static final String TOUS_LES_MOTIFS = "Tous les motifs";

    // ---------- Éléments de l'écran (même nom que les fx:id du FXML) ----------
    @FXML private Label statTotal;
    @FXML private Label statRenforces;
    @FXML private Label statDerniere;
    @FXML private Label labelAffiches;
    @FXML private TextField champRecherche;
    @FXML private ComboBox<String> comboMotif;
    @FXML private TableView<Archive> tableArchives;
    @FXML private TableColumn<Archive, String> colReference;
    @FXML private TableColumn<Archive, String> colIncident;
    @FXML private TableColumn<Archive, String> colMotif;
    @FXML private TableColumn<Archive, String> colDate;
    @FXML private Label labelDetailTitre;
    @FXML private Label labelDetailLigne1;
    @FXML private Label labelDetailLigne2;
    @FXML private Label labelDetailLigne3;
    @FXML private TextField champIncident;
    @FXML private ComboBox<String> comboMotifArchivage;
    @FXML private Label labelInfo;

    // ---------- Données ----------
    private final ArchiveService service = new ArchiveService();

    // Format de date affiché : "5 déc. 2026 · 09:32"
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", Locale.FRENCH);

    // ---------- Initialisation : appelée automatiquement quand l'écran se charge ----------
    @FXML
    public void initialize() {

        // Contenu de chaque colonne
        colReference.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdArchive()));
        colIncident.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdIncident()));
        colMotif.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotifArchivage()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateArchivage().format(format)));

        // Colonne "Référence" en vert gras (style défini dans gabes.css)
        colReference.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String texte, boolean vide) {
                super.updateItem(texte, vide);
                getStyleClass().remove("reference");
                setText(vide ? null : texte);
                if (!vide) {
                    getStyleClass().add("reference");
                }
            }
        });

        // Colonne "Motif" : vert pour les dossiers renforcés, gris pour les autres
        colMotif.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String texte, boolean vide) {
                super.updateItem(texte, vide);
                getStyleClass().removeAll("motif-renforce", "motif-historique");
                setText(vide ? null : texte);
                if (!vide) {
                    getStyleClass().add(ArchiveService.MOTIF_ALERTE_VALIDEE.equals(texte)
                            ? "motif-renforce" : "motif-historique");
                }
            }
        });

        // Liste déroulante du filtre
        comboMotif.setItems(FXCollections.observableArrayList(
                TOUS_LES_MOTIFS, ArchiveService.MOTIF_ALERTE_VALIDEE, ArchiveService.MOTIF_HISTORIQUE));
        comboMotif.setValue(TOUS_LES_MOTIFS);
        comboMotif.setOnAction(e -> rafraichir());

        // Liste déroulante du formulaire d'archivage
        comboMotifArchivage.setItems(FXCollections.observableArrayList(
                ArchiveService.MOTIF_ALERTE_VALIDEE, ArchiveService.MOTIF_HISTORIQUE));
        comboMotifArchivage.setValue(ArchiveService.MOTIF_HISTORIQUE);

        // La recherche se met à jour à chaque lettre tapée
        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rafraichir());

        // Quand on sélectionne une ligne, on affiche son détail
        tableArchives.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancienne, selectionnee) -> afficherDetail(selectionnee));

        chargerDonneesDeTest();
        rafraichir();
    }

    // ---------- Action du bouton "Archiver" ----------
    @FXML
    private void onArchiver() {
        try {
            // Le service refuse un incident vide ou déjà archivé
            Archive a = service.archiver(champIncident.getText() == null ? "" : champIncident.getText().trim(),
                    comboMotifArchivage.getValue());
            champIncident.clear();
            champRecherche.clear();
            comboMotif.setValue(TOUS_LES_MOTIFS);
            rafraichir();
            tableArchives.getSelectionModel().select(a);
            afficherInfo("Dossier " + a.getIdArchive() + " archivé.", true);
        } catch (IllegalStateException | IllegalArgumentException e) {
            afficherInfo(e.getMessage(), false);
        }
    }

    // ---------- Méthodes internes ----------

    // Recharge le tableau selon la recherche et le filtre, puis met à jour les chiffres
    private void rafraichir() {
        String idSelection = (tableArchives.getSelectionModel().getSelectedItem() == null)
                ? null : tableArchives.getSelectionModel().getSelectedItem().getIdArchive();

        // 1) recherche par mot-clé (le service demande à chaque archive si elle correspond)
        String mot = champRecherche.getText() == null ? "" : champRecherche.getText().trim();
        List<Archive> trouvees = service.rechercher(mot);

        // 2) filtre par motif
        String motif = comboMotif.getValue();
        List<Archive> affichees = new ArrayList<>();
        for (Archive a : trouvees) {
            if (TOUS_LES_MOTIFS.equals(motif) || a.getMotifArchivage().equals(motif)) {
                affichees.add(a);
            }
        }
        tableArchives.setItems(FXCollections.observableArrayList(affichees));
        tableArchives.refresh();

        List<Archive> toutes = service.getArchives();
        labelAffiches.setText(affichees.size() + " dossier(s) affiché(s) sur " + toutes.size());
        majChiffres(toutes);

        // On resélectionne l'archive qui l'était avant le rechargement, si elle est encore visible
        Archive aReselectionner = null;
        for (Archive a : affichees) {
            if (a.getIdArchive().equals(idSelection)) {
                aReselectionner = a;
            }
        }
        if (aReselectionner != null) {
            tableArchives.getSelectionModel().select(aReselectionner);
        }
        afficherDetail(tableArchives.getSelectionModel().getSelectedItem());
    }

    // Met à jour les trois cartes de chiffres
    private void majChiffres(List<Archive> toutes) {
        statTotal.setText(String.valueOf(toutes.size()));

        int renforces = 0;
        Archive derniere = null;
        for (Archive a : toutes) {
            if (ArchiveService.MOTIF_ALERTE_VALIDEE.equals(a.getMotifArchivage())) {
                renforces++;
            }
            if (derniere == null || a.getDateArchivage().isAfter(derniere.getDateArchivage())) {
                derniere = a;
            }
        }
        statRenforces.setText(String.valueOf(renforces));
        statDerniere.setText(derniere == null ? "-" : derniere.getDateArchivage().format(
                DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH)));
    }

    // Affiche le détail de l'archive choisie (ou un message vide)
    private void afficherDetail(Archive a) {
        if (a == null) {
            labelDetailTitre.setText("Sélectionnez un dossier pour consulter son archive.");
            labelDetailLigne1.setText("");
            labelDetailLigne2.setText("");
            labelDetailLigne3.setText("");
            return;
        }
        boolean renforce = ArchiveService.MOTIF_ALERTE_VALIDEE.equals(a.getMotifArchivage());
        labelDetailTitre.setText("Archive " + a.getIdArchive());
        labelDetailLigne1.setText("Incident : " + a.getIdIncident());
        labelDetailLigne2.setText("Motif : " + a.getMotifArchivage() + "  ·  Archivé le "
                + a.getDateArchivage().format(format));
        labelDetailLigne3.setText(renforce
                ? "Dossier renforcé : conserve le signalement, les pièces jointes, l'intervention, l'analyse et l'évaluation."
                : "Historique opérationnel : conserve les informations d'identification du signalement.");
    }

    // Message de retour du formulaire : vert si réussi, rouge si refusé
    private void afficherInfo(String message, boolean succes) {
        labelInfo.setText(message);
        labelInfo.getStyleClass().removeAll("info-ok", "info-erreur");
        labelInfo.getStyleClass().add(succes ? "info-ok" : "info-erreur");
    }

    // Données fictives pour tester l'écran
    private void chargerDonneesDeTest() {
        service.archiver("SG-0239", ArchiveService.MOTIF_ALERTE_VALIDEE);
        service.archiver("SG-0231", ArchiveService.MOTIF_HISTORIQUE);
        service.archiver("SG-0227", ArchiveService.MOTIF_HISTORIQUE);
        service.archiver("SG-0219", ArchiveService.MOTIF_ALERTE_VALIDEE);
        service.archiver("SG-0208", ArchiveService.MOTIF_HISTORIQUE);
        service.archiver("SG-0196", ArchiveService.MOTIF_HISTORIQUE);
    }
}