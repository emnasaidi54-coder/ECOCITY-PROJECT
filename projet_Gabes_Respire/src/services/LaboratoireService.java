package services;

import models.TacheDeRanim.AnalyseLaboratoire;
import models.TacheDeRanim.EvaluerRisque;
import models.TacheDeRanim.Prelevement;

import java.util.List;
import java.util.Optional;

public interface LaboratoireService
{
    //pour les prelevements
    void ajouterPrelevement(String idIncident, Prelevement prelevement);
    List<Prelevement> prelevementsDeIncident(String idIncident);
    Optional<Prelevement> trouverPrelevement(String idPrelevement);
   //pour les analyses
    void ajouterAnalyse(String idPrelevement, AnalyseLaboratoire analyse);
    List<AnalyseLaboratoire> analysesDeIncident(String idIncident);
    Optional<AnalyseLaboratoire> trouverAnalyse(String idAnalyse);
    //pour les evaluations
    void ajouterEvaluation(String idIncident, EvaluerRisque evaluation);
    List<EvaluerRisque> evaluationsDeIncident(String idIncident);
    Optional<EvaluerRisque> trouverEvaluation(String idEvaluation);
}
