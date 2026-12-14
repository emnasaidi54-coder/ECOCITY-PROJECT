package models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;//pour générer des idIncidents aléatoirement
import services.TacheDeDouis.ArchiveService;
public class Incident implements Suivable {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final String idIncident;
    private String descriptionConfirmee;
    private LocalDateTime dateVerification;
    private StatutIncident etatIncident=StatutIncident.EN_ATTENTE;
    private final Signalement signalement;
    private final ArrayList<Intervention> interventions = new ArrayList<>();//Un même incident nécessite souvent plusieurs interventions successives sur le terrain
    private final ArrayList<String> historique = new ArrayList<>();
    ArchiveService service = new ArchiveService();

//ouvre un incident à partir d'un signalement.
    public Incident(Signalement signalement, String descriptionConfirmee) {
        if (signalement == null) {
            throw new IllegalArgumentException("Le signalement est obligatoire.");
        }
        if (signalement.getStatut() == StatutSignalement.REJETE) {
            throw new IllegalStateException("Un signalement rejeté ne peut pas devenir un incident.");
        }
        if (signalement.getStatut() != StatutSignalement.NOUVEAU) {
            throw new IllegalStateException("Le signalement " + signalement.getIdSignalement()
                    + " est déjà pris en charge (statut : " + signalement.getStatut() + ").");
        }
        if (descriptionConfirmee == null || descriptionConfirmee.isBlank()) {
            throw new IllegalArgumentException("La description confirmée est obligatoire.");
        }

        this.idIncident = "INC-" + UUID.randomUUID();
        this.signalement = signalement;
        this.descriptionConfirmee = descriptionConfirmee;
        signalement.setStatut(StatutSignalement.EN_COURS);
        ajouterHistorique("Création de l'incident à partir du signalement " + signalement.getIdSignalement());

    }
    public void confirmerIncident() {
        if (etatIncident != StatutIncident.EN_ATTENTE) {
            throw new IllegalStateException("Impossible de confirmer : l'incident est déjà "
                    + etatIncident.getLibelle().toLowerCase() + " (aucun retour en arrière possible).");
        }
        etatIncident = StatutIncident.EN_COURS;
        dateVerification = LocalDateTime.now();
        ajouterHistorique("Incident confirmé après vérification");
    }
    public void mettreAJourIncident(String nouvelleDescription) {
        if (etatIncident == StatutIncident.RESOLU) {
            throw new IllegalStateException("Impossible de modifier un incident résolu.");
        }
        if (nouvelleDescription == null || nouvelleDescription.isBlank()) {
            throw new IllegalArgumentException("La description ne peut pas être vide.");
        }
        this.descriptionConfirmee = nouvelleDescription.trim();
        ajouterHistorique("Description mise à jour : " + descriptionConfirmee);
    }
    public void cloturerIncident() {
        if (etatIncident != StatutIncident.EN_COURS) {
            throw new IllegalStateException(
                    "Impossible de clôturer : Seul un incident en cours peut être clôturé.");
        }
        for (Intervention i : interventions) {
            if (i.getStatut() != StatutIntervention.TERMINEE) {
                throw new IllegalStateException("Impossible de clôturer : l'intervention "
                        + i.getIdIntervention() + " est encore "
                        + i.getStatut().getLibelle());
            }
        }
        etatIncident = StatutIncident.RESOLU;
        signalement.setStatut(StatutSignalement.TRAITE);
        ajouterHistorique("Incident clôturé");
        ajouterHistorique("Dossier transmis à l'archive");
        service.archiver(idIncident,"incident résolu ");

    }

    public List<Intervention> getInterventions() {
        return List.copyOf(interventions);
    }

    public String getIdIncident() {
        return idIncident;
    }

    public String getDescriptionConfirmee() {
        return descriptionConfirmee;
    }

    public LocalDateTime getDateVerification() {
        return dateVerification;
    }

    public StatutIncident getEtatIncident() {
        return etatIncident;
    }

    public Signalement getSignalement() {
        return signalement;
    }


    void ajouterIntervention(Intervention i) {
        interventions.add(i);
    }

    void retirerIntervention(Intervention i) {
        interventions.remove(i);
    }

    @Override
    public String consulterEtat() {
        return etatIncident.getLibelle();
    }

    @Override
    public void ajouterHistorique(String entree) {
        String dateHeureActuelle = LocalDateTime.now().format(FORMAT);

        this.historique.add("[" + dateHeureActuelle + "] " + entree);

    }
    public List<String> getHistorique() {
        return List.copyOf(historique);
    }
    public String getIdCourt() {
        return idIncident.length() > 12 ? idIncident.substring(0, 12).toUpperCase() : idIncident;
    }

    public String getEtat() {
        return consulterEtat();
    }

    public String getDateAffichee() {
        if (signalement.getDateSignalement() != null) {
            return signalement.getDateSignalement().format(FORMAT);
        }
        return "—";
    }
}
