package models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;



public abstract class Signalement implements Suivable {
    protected String idCitoyen;
    protected String  idSignalement ,description,localisation ;
    protected LocalDateTime dateSignalement ,dateObservation ;
    protected StatutSignalement statut;
    //liste pour les pieces jointes concernant ce signalement
    private ArrayList<PieceJointe> piecesJointes = new ArrayList<>();
    private ArrayList<String> historique = new ArrayList<>();
    protected static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");


    public abstract String getCategorie();

    public Signalement(String idCitoyen, String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation) {
        this.idCitoyen = idCitoyen;
        this.idSignalement = idSignalement;
        this.description = description;
        this.localisation = localisation;
        this.dateSignalement = dateSignalement;
        this.dateObservation = dateObservation;
        this.statut = StatutSignalement.NOUVEAU;
        ajouterHistorique("Signalement créé");
    }

    static final Scanner sc = new Scanner(System.in);
    public Signalement() {
        System.out.println("Identifiant du signalement :");
        this.idSignalement = sc.nextLine();
        System.out.println("Description :");
        this.description = sc.nextLine();
        System.out.println("Localisation :");
        this.localisation = sc.nextLine();
        System.out.println("Date d'observation (jj/mm/aaaa hh:mm) :");
        this.dateObservation = LocalDateTime.parse(sc.nextLine(), FORMAT);
        this.dateSignalement = LocalDateTime.now();
        this.statut = StatutSignalement.NOUVEAU;  // statut initial toujours NOUVEAU
        ajouterHistorique("Signalement créé");//enregistrement des traces
    }

    public String getIdCitoyen() {
        return idCitoyen;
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

    public ArrayList<PieceJointe> getPiecesJointes() {
        return piecesJointes;
    }

    public ArrayList<String> getHistorique() {
        return historique;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    // Vérifie si le changement de statut est autorisé
    public boolean peutPasserA(StatutSignalement nouveauStatut) {
        if (nouveauStatut == null || nouveauStatut == this.statut) {
            return false;
        }
        return switch (this.statut) {
            case NOUVEAU -> nouveauStatut == StatutSignalement.EN_COURS
                    || nouveauStatut == StatutSignalement.REJETE;
            case EN_COURS -> nouveauStatut == StatutSignalement.TRAITE
                    || nouveauStatut == StatutSignalement.REJETE;
            case TRAITE, REJETE -> false;
        };
    }

    //methode changer Statut
    public void setStatut(StatutSignalement statut) {
        if (!peutPasserA(statut)) {
            System.out.println("Changement impossible ! ");
            return ;
        }
        ajouterHistorique("Statut : " + this.statut + " -> " +statut);
        this.statut = statut;
    }
    // methode pour  modifie les informations du signalement.
    public void modifierSignalement(String description, LocalDateTime dateObservation, String localisation) {
        this.description = description;
        this.dateObservation = dateObservation;
        this.localisation = localisation;
        ajouterHistorique("Informations modifiées");
    }

    public void ajouterPieceJointe(PieceJointe piece) {
        if(piece!=null) {
            piecesJointes.add(piece);
            ajouterHistorique("Pièce jointe ajoutée : " + piece.getNomFichier());}

    }

    public boolean supprimerPieceJointe(PieceJointe piece) {
        if (piece != null && piecesJointes.remove(piece)) {
            ajouterHistorique("Pièce jointe supprimée : " + piece.getNomFichier());
            return true;
        }
        return false;
    }

    @Override
    public String consulterEtat() {
        return "Signalement numero  " + idSignalement + " : " + statut;
    }

    //conservation le traitement effectue au signalement
    @Override
    public void ajouterHistorique(String entree) {
        if (entree != null && !entree.isBlank())
            historique.add(LocalDateTime.now().format(FORMAT) + " - " + entree);
    }

    @Override
    public String toString() {
        return "Signalement{" +
                "idSignalement='" + idSignalement + '\'' +
                ", description='" + description + '\'' +
                ", localisation='" + localisation + '\'' +
                ", dateSignalement=" + dateSignalement +
                ", dateObservation=" + dateObservation +
                ", statut=" + statut +
                ", piecesJointes=" + piecesJointes +
                '}';
    }

}
