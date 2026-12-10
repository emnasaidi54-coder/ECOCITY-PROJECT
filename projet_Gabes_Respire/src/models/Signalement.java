package models;

import java.time.LocalDateTime;
import java.util.ArrayList;

public abstract class Signalement {
    protected String  idSignalement ,description,localisation ;
    protected LocalDateTime dateSignalement ,dateObservation ;
    protected StatutSignalement statut;
    public ArrayList<PieceJointe> piecesJointes = new ArrayList<>();

    public Signalement(String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation) {
        this.idSignalement = idSignalement;
        this.description = description;
        this.localisation = localisation;
        this.dateSignalement = dateSignalement;
        this.dateObservation = dateObservation;
        this.statut=StatutSignalement.NOUVEAU;
    }

    public String getIdSignalement() {
        return idSignalement;
    }

    public String getDescription() {
        return description;
    }

    public String getLocalisation() {
        return localisation;
    }

    public LocalDateTime getDateSignalement() {
        return dateSignalement;
    }

    public LocalDateTime getDateObservation() {
        return dateObservation;
    }

    public StatutSignalement getStatut() {
        return statut;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    //methode changer Statut
    public void setStatut(StatutSignalement statut) {
        this.statut = statut;
    }
    // methode pour  modifie les informations du signalement.
    public void modifierSignalement(String description, LocalDateTime dateObservation, String localisation) {
        this.description = description;
        this.dateObservation = dateObservation;
        this.localisation = localisation;
    }

    public void ajouterPieceJointe(PieceJointe piece) {
        if(piece!=null)
        piecesJointes.add(piece);
    }
}
