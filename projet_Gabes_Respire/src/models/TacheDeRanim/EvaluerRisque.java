package models.TacheDeRanim;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
//EvaluerRisque est l'avis de l'expert sur la gravité d'une pollution
//(niveau Normal, Vigilance ou Alerte), avec sa justification et sa recommandation.
//Règle principale : elle s'appuie UNIQUEMENT sur des analyses validées, jamais sur une simple photo ou un témoignage.
//Serializable = peut être enregistrée dans le fichier
public class EvaluerRisque implements java.io.Serializable, models.TacheDeDouis.Validable{
    private final String idEvaluation;
    private final LocalDateTime dateEvaluation;
    private NiveauRisque niveauRisque;
    private String justification;
    private String recommandation;
    private StatutValidation statutValidation = StatutValidation.En_Attente;
    private final List<AnalyseLaboratoire> analysesSupport;
//refuser un niveau de risque vide (null)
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
//changer le niveau, la justification et la recommandation. Interdit une fois l'évaluation validée
    public void modifierEvaluation(NiveauRisque niveau, String justification, String recommandation)
    {
        if (statutValidation == StatutValidation.Validee)
            throw new IllegalStateException("Évaluation validée : modification interdite");
        this.niveauRisque = exigerNiveau(niveau);
        this.justification = AnalyseLaboratoire.exigerTexte(justification, "justification");
        this.recommandation = recommandation == null ? "" : recommandation.trim();
    }

    // version "Validable" de la validation ; elle appelle validerEvaluation()
    @Override
    public void valider()
    {
        validerEvaluation();
    }
//refuser l'évaluation (état Rejetee). Impossible si elle est déjà validée. "motif" n'est pas conservé
    @Override
    public void refuser(String motif)
    {
        if (statutValidation == StatutValidation.Validee)
            throw new IllegalStateException("Évaluation déjà validée : refus impossible");
        this.statutValidation = StatutValidation.Rejetee;
    }
    public void validerEvaluation()
    {
        evaluer();
        this.statutValidation = StatutValidation.Validee;
    }
//getters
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
    public String toString()
    {
        String ids = "";
        for (AnalyseLaboratoire a : analysesSupport)
        {
            ids = ids + (ids.isEmpty() ? "" : ", ") + a.getIdAnalyse();
        }
        String reco = recommandation.isBlank() ? "(aucune)" : recommandation;
        return idEvaluation + " - " + niveauRisque + " (" + statutValidation + ")\n"
                + "Justification : " + justification + "\n"
                + "Recommandation : " + reco + "\n"
                + "Analyses : " + ids + "\n"
                + "Date : " + dateEvaluation.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }








}
