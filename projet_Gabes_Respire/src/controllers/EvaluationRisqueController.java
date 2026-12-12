package controllers;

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

public class EvaluationRisqueController {
    private final LaboratoireService service;

    public EvaluationRisqueController(LaboratoireService service) {
        this.service = service;
    }

    // Analyses que l'expert peut choisir : validées ET pas encore utilisées dans une évaluation
    public List<AnalyseLaboratoire> analysesDisponibles(Incident incident) {
        List<AnalyseLaboratoire> libres = new ArrayList<>();
        for (AnalyseLaboratoire a : service.analysesDeIncident(incident.getIdIncident())) {
            if (a.estValidee() && !dejaEvaluee(incident, a)) {
                libres.add(a);
            }
        }
        return libres;
    }

    private boolean dejaEvaluee(Incident incident, AnalyseLaboratoire a) {
        for (EvaluerRisque e : service.evaluationsDeIncident(incident.getIdIncident())) {
            if (e.getAnalysesSupport().contains(a)) {
                return true;
            }
        }
        return false;
    }

    public EvaluerRisque creer(Incident incident, Expert expert, String id, NiveauRisque niveau,
                               String justification, String recommandation, List<AnalyseLaboratoire> choisies) {
        if (expert == null) {
            throw new IllegalArgumentException("Seul un expert peut évaluer un risque");
        }
        if (choisies == null || choisies.isEmpty()) {
            throw new IllegalArgumentException("Choisissez au moins une analyse dans la liste");
        }
        List<AnalyseLaboratoire> disponibles = analysesDisponibles(incident);
        for (AnalyseLaboratoire a : choisies) {
            if (!disponibles.contains(a)) {
                throw new IllegalStateException("Analyse non disponible : " + a.getIdAnalyse());
            }
        }
        if (service.trouverEvaluation(id == null ? "" : id.trim()).isPresent()) {
            throw new IllegalStateException("Cet identifiant d'évaluation existe déjà");
        }
        EvaluerRisque e = new EvaluerRisque(id, niveau, justification, recommandation, choisies);
        e.evaluer();   // vérifie la cohérence (analyses validées, recommandation si Alerte)
        service.ajouterEvaluation(incident.getIdIncident(), e);
        incident.ajouterHistorique("Évaluation " + e.getIdEvaluation() + " (" + niveau + ") par " + expert.getNom());
        return e;
    }

    public void modifier(Incident incident, String idEvaluation, NiveauRisque niveau,
                         String justification, String recommandation) {
        EvaluerRisque e = trouver(idEvaluation);
        e.modifierEvaluation(niveau, justification, recommandation);
        service.sauvegarder();
        incident.ajouterHistorique("Évaluation " + idEvaluation + " modifiée");
    }

    // Valide l'évaluation. Si le niveau est Alerte, prépare une Alerte (classe du membre 6) en attente de validation.
    public Alerte valider(Incident incident, String idEvaluation) {
        EvaluerRisque e = trouver(idEvaluation);
        e.validerEvaluation();
        service.sauvegarder();
        incident.ajouterHistorique("Évaluation " + idEvaluation + " validée");
        if (e.getNiveauRisque() != NiveauRisque.Alerte) {
            return null;
        }
        String zone = incident.getSignalement().getLocalisation();
        return new Alerte("AL-" + idEvaluation, "Alerte pollution - " + zone, e.getRecommandation(), zone);
    }

    // Lien avec le membre 6 : motif à donner à ArchiveService.archiver(...) à la clôture de l'incident
    public String motifArchivage(Incident incident) {
        for (EvaluerRisque e : service.evaluationsDeIncident(incident.getIdIncident())) {
            if (e.getNiveauRisque() == NiveauRisque.Alerte && e.getStatutValidation() == models.TacheDeRanim.StatutValidation.Validee) {
                return ArchiveService.MOTIF_ALERTE_VALIDEE;
            }
        }
        return ArchiveService.MOTIF_HISTORIQUE;
    }

    private EvaluerRisque trouver(String idEvaluation) {
        Optional<EvaluerRisque> e = service.trouverEvaluation(idEvaluation);
        if (e.isEmpty()) {
            throw new IllegalArgumentException("Évaluation introuvable : " + idEvaluation);
        }
        return e.get();
    }


}
