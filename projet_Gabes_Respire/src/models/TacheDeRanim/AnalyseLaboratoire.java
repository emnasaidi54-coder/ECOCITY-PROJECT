package models.TacheDeRanim;

import java.time.LocalDateTime;

public class AnalyseLaboratoire
{
    public static String exigerTexte(String idPrelevement, String idPrelevement1) {
        return null;
    }

    private final String idAnalyse;        // final : l'identifiant ne change jamais
    private String typeAnalyse;
    private final LocalDateTime dateAnalyse;
    private String resultat;               // null tant que le labo n'a pas répondu
    private String uniteMesure;
    private String laboratoire;
    private StatutValidation statutValidation;

    public AnalyseLaboratoire(String idAnalyse, String typeAnalyse, LocalDateTime dateAnalyse, String laboratoire)
    {
        this.idAnalyse = exigerTexte(idAnalyse, "idAnalyse");
        this.typeAnalyse = exigerTexte(typeAnalyse, "typeAnalyse");
        if (dateAnalyse == null) throw new IllegalArgumentException("dateAnalyse obligatoire");//throw new au lieu de if ... elle indique que c ets une obligation
        this.dateAnalyse = dateAnalyse;
        this.laboratoire = exigerTexte(laboratoire, "laboratoire");
        this.statutValidation = StatutValidation.En_Attente;
    }

//saisie du resultat de l analyse par l expert
    public void enregistrerResultat(String resultat, String uniteMesure)
    {
        if (statutValidation == StatutValidation.Validee)
            throw new IllegalStateException("Analyse déjà validée : résultat non modifiable");
        this.resultat = exigerTexte(resultat, "resultat");
        this.uniteMesure = exigerTexte(uniteMesure, "uniteMesure");
        this.statutValidation = StatutValidation.En_Attente; // une nouvelle saisie annule un rejet
    }





}
