package controllers;

import models.Incident;
import models.TacheDeRanim.AnalyseLaboratoire;
import models.TacheDeRanim.EvaluerRisque;
import models.TacheDeRanim.NiveauRisque;
import services.LaboratoireService;

import java.util.ArrayList;
import java.util.List;

public class EvaluationRisqueController
{
    private final LaboratoireService service;
    //constructeur
    public EvaluationRisqueController(LaboratoireService service)
    {
        this.service = service;
    }
//Le controleur filtre les analyses validees crée l evaluation la fait verifier puis l enregistre
    public EvaluerRisque creer(Incident incident, String id, NiveauRisque niveau, String justification, String recommandation)
    {
        List<AnalyseLaboratoire> validees = new ArrayList<>();
        for (AnalyseLaboratoire a : service.analysesDeIncident(incident.getIdIncident()))
        {
            if (a.estValidee())
            {
                validees.add(a);
            }
        }
        EvaluerRisque e = new EvaluerRisque(id, niveau, justification, recommandation, validees);
        e.evaluer();   // refuse s il n y a aucune analyse validee
        service.ajouterEvaluation(incident.getIdIncident(), e);
        return e;
    }

}
