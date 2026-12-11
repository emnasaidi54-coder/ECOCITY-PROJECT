package models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AgentIntervenant extends Utilisateur {
    // 1. ATTRIBUTS (en haut de la classe : remplacement de interventionsAssignees)
    private String specialite;
    private final List<Intervention> interventions = new ArrayList<>();

    // 2. CONSTRUCTEUR
    public AgentIntervenant(String id, String nom, String prenom, String email,
                            String motDePasseHash, String telephone, String specialite) {
        super(id, nom, prenom, email, motDePasseHash, telephone);
        this.specialite = specialite;
    }

    // 3. GETTERS ET SETTERS
    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public List<Intervention> getInterventions() {
        return interventions;
    }

    // 4. MÉTHODES MÉTIER (vos méthodes + celles demandées par le Membre 4)
    public boolean verifierSignalement(String idSignalement, boolean infosCompletes) {
        return idSignalement != null && !idSignalement.trim().isEmpty() && infosCompletes;
    }

    public void enregistrerIntervention(Intervention i) {
        if (i != null && !interventions.contains(i)) {
            interventions.add(i);
        }
    }

    public void retirerIntervention(Intervention i) {
        interventions.remove(i);
    }

    public boolean estDisponible(LocalDateTime creneau, Intervention exclue) {
        for (Intervention i : interventions) {
            if (i == exclue) {
                continue;
            }
            boolean active = i.getStatut() == StatutIntervention.PLANIFIEE
                          || i.getStatut() == StatutIntervention.EN_COURS;

            if (active && i.getDateIntervention() != null
                    && i.getDateIntervention().toLocalDate().equals(creneau.toLocalDate())) {
                return false; // l'agent a déjà une intervention ce jour-là
            }
        }
        return true;
    }

    public void mettreAJourStatut(String idDossier, String nouveauStatut) {
        System.out.println("Agent " + getNom() + " : dossier " + idDossier + " mis à jour -> " + nouveauStatut);
    }

    // 5. POLYMORPHISME (en bas de la classe : mise à jour avec interventions.size())
    @Override
    public String toString() {
        return "AgentIntervenant {id='" + id + "', nom='" + nom + " " + prenom
                + "', specialite='" + specialite + "', interventions=" + interventions.size() + "}";
    }
}