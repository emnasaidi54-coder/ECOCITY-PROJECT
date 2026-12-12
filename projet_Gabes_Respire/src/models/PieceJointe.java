package models;

import java.time.LocalDateTime;
import java.util.Scanner;

public class PieceJointe {
    private String idPiece;
    private String nomFichier;
    private String typeFichier; // photo ou vidéo ou document
    private String cheminFichier;
    private LocalDateTime dateAjout;

    public PieceJointe(String idPiece, String nomFichier, String typeFichier, String cheminFichier, LocalDateTime dateAjout) {
        this.idPiece = idPiece;
        this.nomFichier = nomFichier;
        this.typeFichier = typeFichier;
        this.cheminFichier = cheminFichier;
        this.dateAjout = dateAjout;
    }
    Scanner sc=new Scanner(System.in);
    public PieceJointe() {
        System.out.println("Identifiant de la pièce :");
        this.idPiece = sc.nextLine();
        System.out.println("Nom du fichier :");
        this.nomFichier = sc.nextLine();
        System.out.println("Type du fichier (photo, vidéo ou document) :");
        this.typeFichier = sc.nextLine();
        System.out.println("Chemin du fichier :");
        this.cheminFichier = sc.nextLine();
        this.dateAjout = LocalDateTime.now(); // la date d'ajout est celle de maintenant
    }

    public String getIdPiece() {
        return idPiece;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public String getTypeFichier() {
        return typeFichier;
    }

    public String getCheminFichier() {
        return cheminFichier;
    }

    public LocalDateTime getDateAjout() {
        return dateAjout;
    }

    public void setNomFichier(String nomFichier) {
        this.nomFichier = nomFichier;
    }

    @Override
    public String toString() {
        return "PieceJointe{" +
                "idPiece='" + idPiece + '\'' +
                ", nomFichier='" + nomFichier + '\'' +
                ", typeFichier='" + typeFichier + '\'' +
                ", cheminFichier='" + cheminFichier + '\'' +
                ", dateAjout=" + dateAjout +
                '}';
    }
}
