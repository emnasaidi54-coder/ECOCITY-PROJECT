package models;

import java.time.LocalDateTime;

public class PieceJointe {
    private String idPiece;
    private String nomFichier;
    private String typeFichier; // photo ou vidéo
    private String cheminFichier;
    private LocalDateTime dateAjout;

    public PieceJointe(String idPiece, String nomFichier, String typeFichier, String cheminFichier, LocalDateTime dateAjout) {
        this.idPiece = idPiece;
        this.nomFichier = nomFichier;
        this.typeFichier = typeFichier;
        this.cheminFichier = cheminFichier;
        this.dateAjout = dateAjout;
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
}
