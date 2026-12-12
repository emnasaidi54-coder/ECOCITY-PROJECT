package views;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Thème du module 5, inspiré de l'espace Agent : fond crème, accent doré, cartes arrondies. */
class Theme {

    static final String FOND = "#F6F1E4";       // fond de la page
    static final String CARTE = "#FCFAF4";      // fond des cartes
    static final String BORDURE = "#E2D8C0";    // contour des cartes et des champs
    static final String OR = "#D9A243";         // bouton principal et ligne de titre
    static final String OR_FONCE = "#C48A2B";   // bouton principal au survol
    static final String TEXTE = "#243447";      // titres
    static final String VERT = "#2F6B57";       // fil d'Ariane
    static final String GRIS = "#6B7280";       // sous-titres

    static void page(Pane p) {
        p.setStyle("-fx-background-color: " + FOND + ";");
    }

    // En-tête : fil d'Ariane, grand titre, sous-titre, ligne dorée
    static VBox entete(String fil, String titre, String sousTitre) {
        Label l1 = new Label(fil);
        l1.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: " + VERT + ";");
        Label l2 = new Label(titre);
        l2.setStyle("-fx-font-size: 26; -fx-font-weight: bold; -fx-text-fill: " + TEXTE + ";");
        Label l3 = new Label(sousTitre);
        l3.setWrapText(true);
        l3.setStyle("-fx-text-fill: " + GRIS + ";");
        Region ligne = new Region();
        ligne.setPrefHeight(2);
        ligne.setStyle("-fx-background-color: " + OR + ";");
        return new VBox(4, l1, l2, l3, ligne);
    }

    // Carte arrondie avec un titre
    static VBox carte(String titre, Node... contenu) {
        Label t = new Label(titre);
        t.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: " + TEXTE + ";");
        VBox c = new VBox(10, t);
        c.getChildren().addAll(contenu);
        c.setPadding(new Insets(15));
        c.setStyle("-fx-background-color: " + CARTE + "; -fx-border-color: " + BORDURE + ";"
                + " -fx-border-radius: 12; -fx-background-radius: 12;");
        return c;
    }

    // Deux colonnes : la liste à gauche (large), le formulaire à droite
    static HBox colonnes(Node gauche, Node droite) {
        HBox h = new HBox(15, gauche, droite);
        HBox.setHgrow(gauche, Priority.ALWAYS);
        return h;
    }

    static void champ(TextField t) {
        t.setStyle("-fx-background-color: white; -fx-border-color: " + BORDURE + ";"
                + " -fx-border-radius: 6; -fx-background-radius: 6; -fx-focus-color: " + OR + ";"
                + " -fx-faint-focus-color: transparent;");
    }

    static void combo(ComboBox<?> c) {
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle("-fx-background-color: white; -fx-border-color: " + BORDURE + ";"
                + " -fx-border-radius: 6; -fx-background-radius: 6;");
    }

    static void liste(ListView<?> l) {
        l.setStyle("-fx-control-inner-background: white; -fx-border-color: " + BORDURE + ";"
                + " -fx-selection-bar: #F1DDB0; -fx-selection-bar-non-focused: #F1DDB0;");
    }

    static void etiquette(Label l) {
        l.setWrapText(true);
        l.setStyle("-fx-text-fill: " + GRIS + "; -fx-font-size: 12;");
    }

    private static void bouton(Button b, String fond, String survol, String texte, String bord) {
        b.setMaxWidth(Double.MAX_VALUE);
        String normal = "-fx-background-color: " + fond + "; -fx-text-fill: " + texte + ";"
                + " -fx-font-weight: bold; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-border-color: " + bord + "; -fx-cursor: hand; -fx-padding: 7 12 7 12;";
        String over = normal.replace(fond, survol);
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(over));
        b.setOnMouseExited(e -> b.setStyle(normal));
    }

    // Bouton doré (action principale), comme « Confirmer l'incident »
    static void boutonPrincipal(Button b) {
        bouton(b, OR, OR_FONCE, "#3A2A0B", OR);
    }

    // Bouton crème à contour (action secondaire)
    static void boutonSecondaire(Button b) {
        bouton(b, CARTE, "#F1E9D2", TEXTE, BORDURE);
    }
}
