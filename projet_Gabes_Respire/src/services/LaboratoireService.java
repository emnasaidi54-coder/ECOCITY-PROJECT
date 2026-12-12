package services;

import models.TacheDeRanim.AnalyseLaboratoire;
import models.TacheDeRanim.EvaluerRisque;
import models.TacheDeRanim.Prelevement;

import java.util.List;
import java.util.Optional;
//Optional est une boîte qui contient soit une valeur,soit rien.
// Elle sert à éviter de renvoyer null, qui provoque l'erreur NullPointerException quand on l'utilise sans vérifier.
public interface LaboratoireService
{
    // pour les prélèvements
    void ajouterPrelevement(String idIncident, Prelevement prelevement);
    List<Prelevement> prelevementsDeIncident(String idIncident);
    Optional<Prelevement> trouverPrelevement(String idPrelevement);

    // pour les analyses
    void ajouterAnalyse(String idPrelevement, AnalyseLaboratoire analyse);
    List<AnalyseLaboratoire> analysesDeIncident(String idIncident);
    Optional<AnalyseLaboratoire> trouverAnalyse(String idAnalyse);

    // pour les évaluations
    void ajouterEvaluation(String idIncident, EvaluerRisque evaluation);
    List<EvaluerRisque> evaluationsDeIncident(String idIncident);
    Optional<EvaluerRisque> trouverEvaluation(String idEvaluation);

    // à appeler après toute modification d'un objet (enregistre dans le fichier si le service le gère)
    void sauvegarder();
}
