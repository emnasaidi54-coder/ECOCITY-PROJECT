package models.TacheDeRanim;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EvaluerRisque implements java.io.Serializable
{
    private final String idEvaluation;
    private final LocalDateTime dateEvaluation;
    private NiveauRisque niveauRisque;
    private String justification;
    private String recommandation;
    private StatutValidation statutValidation = StatutValidation.En_Attente;
    private final List<AnalyseLaboratoire> analysesSupport;

    private static NiveauRisque exigerNiveau(NiveauRisque n)
    {
        if (n == null) throw new IllegalArgumentException("niveauRisque obligatoire");
        return n;
    }
    //constructeur parametré
    public EvaluerRisque(String idEvaluation, NiveauRisque niveauRisque, String justification, String recommandation, List<AnalyseLaboratoire> analysesSupport)
    {
        this.idEvaluation = AnalyseLaboratoire.exigerTexte(idEvaluation, "idEvaluation");
        this.dateEvaluation = LocalDateTime.now();
        this.niveauRisque = exigerNiveau(niveauRisque);
        this.justification = AnalyseLaboratoire.exigerTexte(justification, "justification");
        this.recommandation = recommandation == null ? "" : recommandation.trim();
        this.analysesSupport = analysesSupport == null ? new ArrayList<>() : new ArrayList<>(analysesSupport);
    }
//verifie que l evaluation est coherente et retourne son niveau
    public NiveauRisque evaluer()
    {
        if (analysesSupport.isEmpty())
            throw new IllegalStateException("Évaluation impossible sans analyse");
        for (AnalyseLaboratoire a : analysesSupport)
        {
            if (!a.estValidee())
                throw new IllegalStateException("Analyse non validée : " + a.getIdAnalyse());
        }
        if (niveauRisque == NiveauRisque.Alerte && recommandation.isBlank())
            throw new IllegalStateException("Une évaluation ALERTE exige une recommandation");
        return niveauRisque;
    }

    public void modifierEvaluation(NiveauRisque niveau, String justification, String recommandation)
    {
        if (statutValidation == StatutValidation.Validee)
            throw new IllegalStateException("Évaluation validée : modification interdite");
        this.niveauRisque = exigerNiveau(niveau);
        this.justification = AnalyseLaboratoire.exigerTexte(justification, "justification");
        this.recommandation = recommandation == null ? "" : recommandation.trim();
    }

//getters
    public void validerEvaluation()
    {
        evaluer();
        this.statutValidation = StatutValidation.Validee;
    }

    public String getIdEvaluation()
    {
        return idEvaluation;
    }
    public LocalDateTime getDateEvaluation()
    {
        return dateEvaluation;
    }
    public NiveauRisque getNiveauRisque()
    {
        return niveauRisque;
    }
    public String getJustification()
    {
        return justification;
    }
    public String getRecommandation()
    {
        return recommandation;
    }
    public StatutValidation getStatutValidation()
    {
        return statutValidation;
    }
    public List<AnalyseLaboratoire> getAnalysesSupport()
    {
        return Collections.unmodifiableList(analysesSupport);
    }

    @Override
    public String toString() {
        return "Evaluation[" + idEvaluation + ", " + niveauRisque + ", " + statutValidation + "]";
    }







}
