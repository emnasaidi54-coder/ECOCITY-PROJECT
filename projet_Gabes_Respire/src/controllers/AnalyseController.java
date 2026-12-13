package controllers;

import models.Expert;
import models.Incident;
import models.StatutIncident;
import models.TacheDeRanim.AnalyseLaboratoire;
import services.LaboratoireService;
import java.util.Optional;
//gérer tout ce qui concerne les analyses de laboratoire : créer, saisir le résultat,
//valider, rejeter. Il applique les règles et garde une trace dans l'historique de l'incident.
public class AnalyseController
{
    private final LaboratoireService service;

    public AnalyseController(LaboratoireService service)
    {
        this.service = service;
    }
//ajouter une analyse à un prélèvement existant.
//cette méthode ne renvoie rien (void) : en cas de problème, elle lance une erreur avec un message
    public void ajouterAnalyse(Incident incident, String idPrelevement, AnalyseLaboratoire a)
    {
        if (incident.getEtatIncident() == StatutIncident.RESOLU)
        {
            throw new IllegalStateException("Incident résolu : analyse refusée");
        }
        if (a == null)
        {
            throw new IllegalArgumentException("Analyse obligatoire");
        }
        if (service.trouverAnalyse(a.getIdAnalyse()).isPresent())
        {
            throw new IllegalStateException("Cet identifiant d'analyse existe déjà");
        }
        if (service.trouverPrelevement(idPrelevement).isEmpty())
        {
            throw new IllegalArgumentException("Prélèvement introuvable");
        }
        service.ajouterAnalyse(idPrelevement, a);
        incident.ajouterHistorique("Analyse " + a.getIdAnalyse() + " créée sur le prélèvement " + idPrelevement);
    }
//saisir le résultat (valeur + unité) d'une analyse
    public void enregistrerResultat(Incident incident, String idAnalyse, String resultat, String unite)
    {
        AnalyseLaboratoire a = trouver(idAnalyse);
        a.enregistrerResultat(resultat, unite);
        service.sauvegarder();
        incident.ajouterHistorique("Résultat saisi pour l'analyse " + idAnalyse);
    }

//valider une analyse. Seul un Expert peut le faire, avec une conclusion écrite
    public void validerAnalyse(Incident incident, String idAnalyse, Expert expert, String conclusion)
    {
        if (expert == null)
        {
            throw new IllegalArgumentException("Seul un expert peut valider une analyse");
        }
        if (conclusion == null || conclusion.isBlank())
        {
            throw new IllegalArgumentException("Conclusion obligatoire");
        }
        AnalyseLaboratoire a = trouver(idAnalyse);
        a.validerAnalyse();
        expert.ajouterResultatAnalyse(idAnalyse, conclusion.trim());
        service.sauvegarder();
        incident.ajouterHistorique("Analyse " + idAnalyse + " validée par " + expert.getNom());
    }
//rejeter une analyse (résultat douteux). Le modèle refuse s'il n'y a pas de résultat
    public void rejeterAnalyse(Incident incident, String idAnalyse)
    {
        AnalyseLaboratoire a = trouver(idAnalyse);
        a.rejeterAnalyse();
        service.sauvegarder();
        incident.ajouterHistorique("Analyse " + idAnalyse + " rejetée");
    }
//retrouver une analyse par son identifiant, ou lancer une erreur si elle n'existe pas.
    private AnalyseLaboratoire trouver(String idAnalyse)
    {
        Optional<AnalyseLaboratoire> a = service.trouverAnalyse(idAnalyse);
        if (a.isEmpty())
        {
            throw new IllegalArgumentException("Analyse introuvable : " + idAnalyse);
        }
        return a.get();
    }
}
