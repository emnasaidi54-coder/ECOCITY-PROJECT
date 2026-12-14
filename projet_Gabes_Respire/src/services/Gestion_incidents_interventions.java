package services;
import models.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class Gestion_incidents_interventions {
    private final List<Signalement> signalements = new ArrayList<>();
    private final List<Incident> incidents = new ArrayList<>();
    private final List<AgentIntervenant> agents = new ArrayList<>();
    public List<Signalement> getSignalements() {
        return  List.copyOf(signalements);
    }


    public List<Incident> getIncidents() {
        return  List.copyOf(incidents);
    }
//récupérer la liste des agents intervenants sous forme d'une copie protégée, afin qu'aucune autre classe ne puisse modifier la liste interne.
    public List<AgentIntervenant> getAgents() {
        return List.copyOf(agents);
    }

    public void initialiserDonneesFictives() {
        signalements.clear();
        incidents.clear();
        agents.clear();

        LocalDateTime maintenant = LocalDateTime.now();

       // valeur d’exemple pour remplir le champ motDePasseHash d’un utilisateur fictif
        String hashDemo = "hash-demo-non-reel";

        // AgentIntervenant(id, nom, prenom, email, motDePasseHash, telephone, specialite)
        AgentIntervenant agent1=new AgentIntervenant("AGT-01", "Ben Ali", "Sami",
                "sami.benali@gabesrespire.tn", hashDemo, "20000001", "Qualité de l'air");
        agents.add(agent1);
        AgentIntervenant agent2=new AgentIntervenant("AGT-02", "Trabelsi", "Leila",
                "leila.trabelsi@gabesrespire.tn", hashDemo, "20000002", "Milieu marin");
        agents.add(agent2);
        AgentIntervenant agent3=new AgentIntervenant("AGT-03", "Mansour", "Karim",
                "karim.mansour@gabesrespire.tn", hashDemo, "20000003", "Sécurité alimentaire");
        agents.add(agent3);
        AgentIntervenant agent4 = new AgentIntervenant("AGT-04", "Gharbi", "Nadia",
                "nadia.gharbi@gabesrespire.tn", hashDemo, "20000004", "Contrôle industriel");
        agents.add(agent4);

        // Signalement(idSignalement, description, localisation, dateSignalement, dateObservation, attribut propre)
        // dateObservation = quand le citoyen a constaté le problème ; dateSignalement = quand il l'a déclaré (plus tard).
        Signalement sig1 = new SignalementAir("ID-001","SIG-001",
                "Odeur chimique inhabituelle près de la zone industrielle.",
                "Zone industrielle de Ghannouch",
                maintenant.minusHours(4), maintenant.minusHours(5), "Odeur chimique");
        Signalement sig2 = new SignalementMarin("ID-002","SIG-002",
                "Mortalité de poissons observée sur la plage de Gabès.",
                "Plage de Gabès",
                maintenant.minusHours(2), maintenant.minusHours(3), "Plage de Gabès");
        Signalement sig3 = new SignalementSecuriteAlimentaire("ID-003","SIG-003",
                "Suspicion de résidus sur des tomates au marché central.",
                "Marché central de Gabès",
                maintenant.minusMinutes(90), maintenant.minusHours(2), "Tomates");
        Signalement sig4 = new SignalementAir("ID-004","SIG-004",
                "Mauvaise odeur (imprécis, probable doublon de SIG-001).",
                "Zone industrielle de Ghannouch",
                maintenant.minusMinutes(30), maintenant.minusHours(1), "Odeur");
        Signalement sigNouveau = new SignalementMarin(
                "ID-001","SIG-005",
                "Déversement anormal d'eaux usées colorées",
                "Littoral de Ghannouch, Gabès",
                LocalDateTime.now(),
                LocalDateTime.now(),
                "Zone Côtière Nord"
        );
        signalements.addAll(List.of(sig1, sig2, sig3, sig4,sigNouveau));
        LocalDateTime demain9h = maintenant.plusDays(1).withHour(9);
        LocalDateTime demain14h = maintenant.plusDays(1).withHour(14);
        LocalDateTime dans3Jours = maintenant.plusDays(3).withHour(10);


        Incident incident1 = creerIncidentDepuisSignalement(sig1,
                "Odeur chimique confirmée par un riverain près de la zone industrielle.");
        Incident incident4 = creerIncidentDepuisSignalement(sigNouveau,
                "Déversement anormal d'eaux usées colorées observé près du littoral de Ghannouch.");


        Incident incident2 = creerIncidentDepuisSignalement(sig2,
                "Mortalité de poissons constatée sur la plage de Gabès.");
        incident2.confirmerIncident();

        Intervention int1 = new Intervention("INT-001", incident1, "Inspection sur site et relevé des concentrations de gaz (SO2 / NH3) près de la zone industrielle.");
        int1.planifier(demain9h, "zone industrielle");
        int1.affecterAgent(agent1);

        Intervention int2 = new Intervention("INT-002", incident2, "Nettoyage de la plage et contrôle de suivi.");
        int2.planifier(maintenant.plusMinutes(10), "Plage de Gabès");
        int2.affecterAgent(agent4);

        Intervention int3 = new Intervention("INT-003", incident2,
                "Inspection complémentaire du littoral.");
        int3.planifier(dans3Jours, "Plage de Gabès");
        int3.affecterAgent(agent2);


        // INT-006 : déjà EN COURS (pour tester « Rédiger un compte rendu » puis « Terminer »)
        Intervention int6 = new Intervention("INT-006", incident4,
                "Relevé de la qualité de l'eau.");
        int6.planifier(maintenant.plusMinutes(5), "Plage de Gabès");
        int6.affecterAgent(agent2);
        int6.demarrerIntervention();



        Incident incident3 = creerIncidentDepuisSignalement(sig3,
                "Résidus suspects sur des tomates du marché central.");
        incident3.confirmerIncident();
        Intervention int5 = new Intervention("INT-005", incident3,
                "Prélèvement d'échantillons de tomates au marché central et envoi au laboratoire pour analyse des résidus.");
        int5.planifier(maintenant.plusMinutes(10), "marché central");
        int5.affecterAgent(agent3);




    }

    public Incident creerIncidentDepuisSignalement(Signalement signalement, String description)
    {
        if (signalement == null) {
            throw new IllegalArgumentException("Le signalement est obligatoire");
        }
        // Vérifie que le signalement existe dans la liste des signalements
        if (!signalements.contains(signalement)) {
            throw new IllegalArgumentException("Signalement inconnu");
        }
        if (signalement.getStatut() == StatutSignalement.REJETE) {
            throw new IllegalStateException("Un signalement rejeté ne peut pas devenir un incident");
        }

        // Un signalement ne peut être lié qu'à un seul incident
        for (Incident incident : incidents) {
            if (incident.getSignalement() == signalement) {
                throw new IllegalStateException("Ce signalement possède déjà un incident");
            }
        }
        // Crée l'objet incident et le conserve dans la liste
        Incident nouvelIncident = new Incident(signalement, description);
        incidents.add(nouvelIncident);
        return nouvelIncident;
    }
    // Renvoie les incidents ayant le statut demandé

    public List<Incident> rechercherIncidentsParStatut(StatutIncident statut) {

        if (statut == null) {
            return getIncidents();
        }

        List<Incident> resultat = new ArrayList<>();

        for (Incident incident : incidents) {
            if (incident.getEtatIncident() == statut) {
                resultat.add(incident);
            }
        }

        return List.copyOf(resultat);
    }
    //rechercher un incident par id
    public Incident rechercherIncidentParId(String idIncident) {
        if (idIncident == null || idIncident.isBlank()) {
            throw new IllegalArgumentException("L'identifiant est obligatoire.");
        }
        String recherche = idIncident.trim();
        for (Incident incident : incidents) {
            if (incident.getIdIncident().equalsIgnoreCase(recherche)) {
                return incident;
            }
        }
        return null;   // aucun incident ne porte cet identifiant
    }

    //retourne toutes les interventions rattachés à tous les incidents
    public List<Intervention> getToutesInterventions() {
        List<Intervention> resultat = new ArrayList<>();
        for (Incident incident : incidents) {
            resultat.addAll(incident.getInterventions());
        }
        return List.copyOf(resultat);
    }
    //filtre par agent
    public List<Intervention> getInterventionsDeAgent(AgentIntervenant agent) {
        List<Intervention> resultat = new ArrayList<>();
        for (Intervention i : getToutesInterventions()) {
            if (i.getAgent() == agent) {
                resultat.add(i);
            }
        }
        return List.copyOf(resultat);
    }


}

