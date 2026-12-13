package models.TacheDeRanim;

import java.time.LocalDateTime;
// une AnalyseLaboratoire est une analyse faite par un laboratoire sur un prélèvement
// Elle contient le résultat et son état de validation.
//Serializable : l'objet peut être enregistré dans le fichier donnees_labo.dat.
public class AnalyseLaboratoire implements java.io.Serializable, models.TacheDeDouis.Validable
{
    private final String idAnalyse;
    private String typeAnalyse;
    private final LocalDateTime dateAnalyse;
    private String resultat;               // null tant que le labo n'a pas répondu
    private String uniteMesure;
    private String laboratoire;
    private StatutValidation statutValidation;

//vérifier qu'un texte n'est pas vide ; sinon l'action est bloquée avec un message.
    static String exigerTexte(String valeur, String champ)
    {
        if (valeur == null || valeur.trim().isEmpty())//ou tout simplement isBlank()
            throw new IllegalArgumentException(champ + " obligatoire");
        return valeur.trim();
    }
//AnalyseLaboratoire:fabriquer une analyse. Elle démarre sans résultat et à l'état En_Attente.
//les champs obligatoires sont vérifiés : un identifiant, un type ou un laboratoire vide est refusé.

    public AnalyseLaboratoire(String idAnalyse, String typeAnalyse, LocalDateTime dateAnalyse, String laboratoire)
    {
        this.idAnalyse = exigerTexte(idAnalyse, "idAnalyse");
        this.typeAnalyse = exigerTexte(typeAnalyse, "typeAnalyse");
        if (dateAnalyse == null) throw new IllegalArgumentException("dateAnalyse obligatoire");//throw new au lieu de if ... elle indique que c ets une obligation
        this.dateAnalyse = dateAnalyse;
        this.laboratoire = exigerTexte(laboratoire, "laboratoire");
        this.statutValidation = StatutValidation.En_Attente;
    }
    //permet à AlerteService de valider ou refuser une analyse
    @Override
    public void valider()
    {
        validerAnalyse();
    }

    @Override
    public void refuser(String motif)
    {
        rejeterAnalyse();
    }
    //les getters
    public String getIdAnalyse()
    {
        return idAnalyse;
    }
    public String getTypeAnalyse()
    {
        return typeAnalyse;
    }
    public LocalDateTime getDateAnalyse()
    {
        return dateAnalyse;
    }
    public String getResultat()
    {
        return resultat;
    }
    public String getUniteMesure()
    {
        return uniteMesure;
    }
    public String getLaboratoire()
    {
        return laboratoire;
    }
    public StatutValidation getStatutValidation()
    {
        return statutValidation;
    }

    //saisie du resultat de l analyse par l expert
    //Interdit si l'analyse est déjà validée
    public void enregistrerResultat(String resultat, String uniteMesure)
    {
        if (statutValidation == StatutValidation.Validee)
            throw new IllegalStateException("Analyse déjà validée : résultat non modifiable");
        this.resultat = exigerTexte(resultat, "resultat");
        this.uniteMesure = exigerTexte(uniteMesure, "uniteMesure");
        this.statutValidation = StatutValidation.En_Attente;
    }
   //donner le résultat sous forme de texte lisible : "6.1 pH" ou "Aucun résultat pour le moment"
    public String consulterResultat()
    {
        if (resultat == null) return "Aucun résultat pour le moment";
        return resultat + " " + uniteMesure;
    }
    //methode pour valider les analyses par un expert: impossible sans avoir le resultat
    public void validerAnalyse()
    {
        if (resultat == null)
            throw new IllegalStateException("Impossible de valider une analyse sans résultat");
        this.statutValidation = StatutValidation.Validee;
    }

    public void rejeterAnalyse() {
        if (resultat == null)
            throw new IllegalStateException("Impossible de rejeter une analyse sans résultat");
        this.statutValidation = StatutValidation.Rejetee;
    }

    public boolean estValidee()
    {
        return statutValidation == StatutValidation.Validee;
    }

    @Override
    public String toString()
    {
        return idAnalyse + " - " + typeAnalyse + " (" + statutValidation + ")\n"
                + "Laboratoire : " + laboratoire + "\n"
                + "Résultat : " + consulterResultat() + "\n"
                + "Date : " + dateAnalyse.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }





}
