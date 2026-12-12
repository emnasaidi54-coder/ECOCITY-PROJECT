package controllers;

import models.Expert;
import models.Incident;
import models.StatutIncident;
import models.TacheDeRanim.AnalyseLaboratoire;
import services.LaboratoireService;
import java.util.Optional;

public class AnalyseController
{
    private final LaboratoireService service;

    public AnalyseController(LaboratoireService service)
    {
        this.service = service;
    }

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

    public void enregistrerResultat(Incident incident, String idAnalyse, String resultat, String unite)
    {
        AnalyseLaboratoire a = trouver(idAnalyse);
        a.enregistrerResultat(resultat, unite);
        service.sauvegarder();
        incident.ajouterHistorique("Résultat saisi pour l'analyse " + idAnalyse);
    }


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

    public void rejeterAnalyse(Incident incident, String idAnalyse)
    {
        AnalyseLaboratoire a = trouver(idAnalyse);
        a.rejeterAnalyse();
        service.sauvegarder();
        incident.ajouterHistorique("Analyse " + idAnalyse + " rejetée");
    }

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
