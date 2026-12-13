package models;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Intervention {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final String idIntervention;
    private LocalDateTime dateIntervention;
    private String lieu;
    private  String description;
    private StatutIntervention statut;
    private String observations;
    private final Incident incident;     // une intervention appartient à un seul incident
    private AgentIntervenant agent;
    public Intervention(String idIntervention, Incident incident, String description) {
        if (idIntervention == null || idIntervention.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de l'intervention est obligatoire.");
        }
        if (incident == null) {
            throw new IllegalArgumentException("Une intervention doit appartenir à un incident.");
        }
        if (incident.getEtatIncident() == StatutIncident.RESOLU) {
            throw new IllegalStateException("Impossible de créer une intervention : l'incident est résolu.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description de l'intervention est obligatoire.");
        }
        this.idIntervention = idIntervention;
        this.incident = incident;
        this.description = description.trim();
        this.statut = StatutIntervention.PLANIFIEE;
        incident.ajouterIntervention(this);//l'intervention en cours de création. Elle s'ajoute elle-même à la liste interventions de l'incident.
    }



    public String getIdIntervention() {
        return idIntervention;
    }

    public LocalDateTime getDateIntervention() {
        return dateIntervention;
    }

    public String getLieu() {
        return lieu;
    }

    public String getDescription() {
        return description;
    }

    public StatutIntervention getStatut() {
        return statut;
    }

    public String getObservations() {
        return observations;
    }

    public Incident getIncident() {
        return incident;
    }

    public AgentIntervenant getAgent() {
        return agent;
    }
    public void planifier(LocalDateTime date, String lieu) {
        if (incident.getEtatIncident() == StatutIncident.RESOLU) {
            throw new IllegalStateException("Impossible de planifier : l'incident est déjà résolu.");
        }
        if (statut != StatutIntervention.PLANIFIEE) {
            throw new IllegalStateException("Impossible de replanifier une intervention "
                    + statut.getLibelle().toLowerCase() + ".");
        }
        if (date == null) {
            throw new IllegalArgumentException("La date de l'intervention est obligatoire.");
        }
        if (lieu == null) {
            throw new IllegalArgumentException("Le lieu de l'intervention est obligatoire.");
        }
        if (date.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Impossible de planifier une intervention dans le passé.");
        }
        this.dateIntervention = date;
        this.lieu = lieu;
        this.statut = StatutIntervention.PLANIFIEE;
        incident.ajouterHistorique("Intervention " + idIntervention + " planifiée le "
                + date.format(FORMAT) + " à " + lieu);
    }

    public void affecterAgent(AgentIntervenant agent) {
        if (agent == null) {
            throw new IllegalArgumentException("L'agent est obligatoire.");
        }
        if (dateIntervention == null) {
            throw new IllegalStateException("Planifiez d'abord l'intervention (date et lieu) avant d'affecter un agent.");
        }
        if (statut != StatutIntervention.PLANIFIEE) {
            throw new IllegalStateException("Impossible de changer l'agent d'une intervention "
                    + statut.getLibelle().toLowerCase() + ".");
        }
        if (!agent.estDisponible(dateIntervention, this)) {
            throw new IllegalStateException("L'agent " + agent.getPrenom() + " " + agent.getNom()
                    + " a déjà une intervention planifiée ou en cours sur ce créneau.");
        }
        if (this.agent != null) {
            this.agent.retirerIntervention(this); // réaffectation
        }
        this.agent = agent;
        agent.enregistrerIntervention(this);
        incident.ajouterHistorique("Intervention " + idIntervention + " affectée à "
                + agent.getPrenom() + " " + agent.getNom());
    }
    public void demarrerIntervention() {
        if (statut != StatutIntervention.PLANIFIEE) {
            throw new IllegalStateException("Impossible de démarrer : l'intervention est déjà "
                    + statut.getLibelle().toLowerCase() + ".");
        }
        if (agent == null) {
            throw new IllegalStateException("Impossible de démarrer : aucun agent n'est affecté.");
        }
        LocalDateTime maintenant = LocalDateTime.now();
        Duration TOLERANCE_DEMARRAGE = Duration.ofMinutes(15);
        if (maintenant.isBefore(dateIntervention.minus(TOLERANCE_DEMARRAGE))) {
            throw new IllegalStateException("Impossible de démarrer avant l'heure prévue ("
                    + dateIntervention.format(FORMAT) + ").");
        }//on ne peut démarrer une intervention qu'avant 15 minutes de sa date prévue

        statut = StatutIntervention.EN_COURS;
        incident.ajouterHistorique("Intervention " + idIntervention + " démarrée");
    }
    public void terminerIntervention() {
        if (statut != StatutIntervention.EN_COURS) {
            throw new IllegalStateException("Impossible de terminer : l'intervention n'est pas en cours.");
        }
        if (observations == null || observations.trim().isEmpty()) {
            throw new IllegalStateException("Impossible de terminer : le compte rendu terrain est vide.");
        }
        statut = StatutIntervention.TERMINEE;
        incident.ajouterHistorique("Intervention " + idIntervention + " terminée");
    }
    public void ajouterCompteRendu(String compteRendu) {
        if (statut != StatutIntervention.EN_COURS) {
            throw new IllegalStateException(
                    "Le compte rendu se saisit pendant l'intervention (statut En cours requis).");
        }
        if (compteRendu == null || compteRendu.trim().isEmpty()) {
            throw new IllegalArgumentException("Le compte rendu ne peut pas être vide.");
        }
        String nouveau = compteRendu.trim();
        if (observations == null || observations.isBlank()) {
            observations = nouveau;
        } else if (!observations.equals(nouveau)) {
            observations = observations + "\n" + nouveau;
        }
        incident.ajouterHistorique("Compte rendu enregistré pour l'intervention " + idIntervention);
    }
    public void annuler() {
        if (statut != StatutIntervention.PLANIFIEE) {
            throw new IllegalStateException("Seule une intervention planifiée peut être annulée.");
        }
        if (agent != null) {
            agent.retirerIntervention(this);
            agent = null;
        }
        incident.retirerIntervention(this);
        incident.ajouterHistorique("Intervention " + idIntervention + " annulée");
    }
    public String getDateAffichee() {
        return dateIntervention == null ? "—" : dateIntervention.format(FORMAT);
    }

    public String getAgentAffiche() {
        return agent == null ? "Non affecté" : agent.getPrenom() + " " + agent.getNom();
    }

    public String getStatutAffiche() {
        return statut.getLibelle();
    }



}
