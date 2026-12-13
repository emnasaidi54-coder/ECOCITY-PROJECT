package controllers;
import services.TacheDeDouis.AlerteService;

import models.Expert;
import models.Incident;
import models.TacheDeDouis.Alerte;
import models.TacheDeRanim.AnalyseLaboratoire;
import models.TacheDeRanim.EvaluerRisque;
import models.TacheDeRanim.NiveauRisque;
import services.LaboratoireService;
import services.TacheDeDouis.ArchiveService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
// gérer les évaluations de risque : proposer à l'expert les analyses utilisables, créer
// l'évaluation, la modifier, la valider (et préparer une alerte si le niveau est Alerte).
public class EvaluationRisqueController
{
    private final LaboratoireService service;
    private final AlerteService alerteService;   // peut rester null (lalerte nest pas conservee)
//constructeur1
    public EvaluationRisqueController(LaboratoireService service)
    {
        this(service, null);
    }
//constructeur2;avec le service d'alertes  pour conserver les alertes créées.
    public EvaluationRisqueController(LaboratoireService service, AlerteService alerteService)
    {
        this.service = service;
        this.alerteService = alerteService;
    }

    // analyses que lexpert peut choisir(validees et pas encore utilisees dans une evaluation)
    public List<AnalyseLaboratoire> analysesDisponibles(Incident incident)
    {
        List<AnalyseLaboratoire> libres = new ArrayList<>();
        for (AnalyseLaboratoire a : service.analysesDeIncident(incident.getIdIncident()))
        {
            if (a.estValidee() && !dejaEvaluee(incident, a))
            {
                libres.add(a);
            }
        }
        return libres;
    }
    //dire si une analyse est déjà utilisée dans une évaluation de l'incident
    private boolean dejaEvaluee(Incident incident, AnalyseLaboratoire a)
    {
        for (EvaluerRisque e : service.evaluationsDeIncident(incident.getIdIncident()))
        {
            if (e.getAnalysesSupport().contains(a))
            {
                return true;
            }
        }
        return false;
    }
//créer une évaluation à partir des analyses choisies dans la liste
    public EvaluerRisque creer(Incident incident, Expert expert, String id, NiveauRisque niveau, String justification, String recommandation, List<AnalyseLaboratoire> choisies)
    {
        if (expert == null)
        {
            throw new IllegalArgumentException("Seul un expert peut évaluer un risque");
        }
        if (choisies == null || choisies.isEmpty())
        {
            throw new IllegalArgumentException("Choisissez au moins une analyse dans la liste");
        }
        List<AnalyseLaboratoire> disponibles = analysesDisponibles(incident);
        for (AnalyseLaboratoire a : choisies)
        {
            if (!disponibles.contains(a))
            {
                throw new IllegalStateException("Analyse non disponible : " + a.getIdAnalyse());
            }
        }
        if (service.trouverEvaluation(id == null ? "" : id.trim()).isPresent())
        {
            throw new IllegalStateException("Cet identifiant d'évaluation existe déjà");
        }
        EvaluerRisque e = new EvaluerRisque(id, niveau, justification, recommandation, choisies);
        e.evaluer();   // verifie la cohérence (analyses validées, recommandation si Alerte)
        service.ajouterEvaluation(incident.getIdIncident(), e);
        incident.ajouterHistorique("Évaluation " + e.getIdEvaluation() + " (" + niveau + ") par " + expert.getNom());
        return e;
    }
   // modifier le niveau, la justification ou la recommandation (interdit si déjà validée : règle dans le modèle)
    public void modifier(Incident incident, String idEvaluation, NiveauRisque niveau,
                         String justification, String recommandation)
    {
        EvaluerRisque e = trouver(idEvaluation);
        e.modifierEvaluation(niveau, justification, recommandation);
        service.sauvegarder();
        incident.ajouterHistorique("Évaluation " + idEvaluation + " modifiée");
    }

    // valide uen evaluation
    public Alerte valider(Incident incident, String idEvaluation) {
        EvaluerRisque e = trouver(idEvaluation);
        e.validerEvaluation();
        service.sauvegarder();
        incident.ajouterHistorique("Évaluation " + idEvaluation + " validée");
        if (e.getNiveauRisque() != NiveauRisque.Alerte)
        {
            return null;
        }
        String zone = incident.getSignalement().getLocalisation();
        String titre = "Alerte pollution - " + zone;
        if (alerteService != null)
        {
            return alerteService.creer(titre, e.getRecommandation(), zone);
        }
        return new Alerte("AL-" + idEvaluation, titre, e.getRecommandation(), zone);
    }
// donner le motif à passer à ArchiveService.archiver(...) à la clôture d'un incident
    public String motifArchivage(Incident incident) {
        for (EvaluerRisque e : service.evaluationsDeIncident(incident.getIdIncident()))
        {
            if (e.getNiveauRisque() == NiveauRisque.Alerte && e.getStatutValidation() == models.TacheDeRanim.StatutValidation.Validee)
            {
                return ArchiveService.MOTIF_ALERTE_VALIDEE;
            }
        }
        return ArchiveService.MOTIF_HISTORIQUE;
    }
//retrouver une évaluation par son identifiant, ou lancer une erreur si elle n'existe pas
    private EvaluerRisque trouver(String idEvaluation)
    {
        Optional<EvaluerRisque> e = service.trouverEvaluation(idEvaluation);
        if (e.isEmpty())
        {
            throw new IllegalArgumentException("Évaluation introuvable : " + idEvaluation);
        }
        return e.get();
    }


}
