package services;

import models.TacheDeRanim.AnalyseLaboratoire;
import models.TacheDeRanim.EvaluerRisque;
import models.TacheDeRanim.Prelevement;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

//cette classe garde en memoire tous les prelevements,
// analyses et evaluations et permet de les ajouter et de les retrouver
public class LaboratoireMemoire implements LaboratoireService, Serializable
{
    //listes parallèles pour le prelevement et son incident
        private final List<Prelevement> prelevements = new ArrayList<>();
        private final List<String> incidentsDesPrelevements = new ArrayList<>();
        //listes paralleles pour l incident et son evaluation
        private final List<EvaluerRisque> evaluations = new ArrayList<>();
        private final List<String> incidentsDesEvaluations = new ArrayList<>();


        @Override
        public void ajouterPrelevement(String idIncident, Prelevement prelevement)
        {
            prelevements.add(prelevement);
            incidentsDesPrelevements.add(idIncident);
            sauvegarder();
        }

        @Override
        public List<Prelevement> prelevementsDeIncident(String idIncident)
        {
            List<Prelevement> resultat = new ArrayList<>();
            for (int i = 0; i < prelevements.size(); i++) {
                if (incidentsDesPrelevements.get(i).equals(idIncident))
                {
                    resultat.add(prelevements.get(i));
                }
            }
            return resultat;
        }

        @Override
        public Optional<Prelevement> trouverPrelevement(String idPrelevement)
        {
            for (Prelevement p : prelevements)
            {
                if (p.getIdPrelevement().equals(idPrelevement))
                {
                    return Optional.of(p);
                }
            }
            return Optional.empty();
        }

        @Override
        public void ajouterAnalyse(String idPrelevement, AnalyseLaboratoire analyse)
        {
            Optional<Prelevement> p = trouverPrelevement(idPrelevement);
            if (p.isPresent() && p.get().associerAnalyse(analyse))
            {
                sauvegarder();
            }
        }

        @Override
        public List<AnalyseLaboratoire> analysesDeIncident(String idIncident)
        {
            List<AnalyseLaboratoire> resultat = new ArrayList<>();
            for (Prelevement p : prelevementsDeIncident(idIncident))
            {
                resultat.addAll(p.getAnalyses());
            }
            return resultat;
        }

        @Override
        public Optional<AnalyseLaboratoire> trouverAnalyse(String idAnalyse)
        {
            for (Prelevement p : prelevements)
            {
                for (AnalyseLaboratoire a : p.getAnalyses())
                {
                    if (a.getIdAnalyse().equals(idAnalyse))
                    {
                        return Optional.of(a);
                    }
                }
            }
            return Optional.empty();
        }

        @Override
        public void ajouterEvaluation(String idIncident, EvaluerRisque evaluation)
        {
            evaluations.add(evaluation);
            incidentsDesEvaluations.add(idIncident);
            sauvegarder();
        }

        @Override
        public List<EvaluerRisque> evaluationsDeIncident(String idIncident)
        {
            List<EvaluerRisque> resultat = new ArrayList<>();
            for (int i = 0; i < evaluations.size(); i++)
            {
                if (incidentsDesEvaluations.get(i).equals(idIncident))
                {
                    resultat.add(evaluations.get(i));
                }
            }
            return resultat;
        }

        @Override
        public Optional<EvaluerRisque> trouverEvaluation(String idEvaluation)
        {
            for (EvaluerRisque e : evaluations)
            {
                if (e.getIdEvaluation().equals(idEvaluation))
                {
                    return Optional.of(e);
                }
            }
            return Optional.empty();
        }

    @Override
    public void sauvegarder() {
    }
}



