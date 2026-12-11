package controllers;

import models.Expert;
import models.TacheDeRanim.AnalyseLaboratoire;
import services.LaboratoireService;

import java.time.LocalDateTime;
import java.util.Optional;

public class AnalyseController
{
    private final LaboratoireService service;
    public AnalyseController(LaboratoireService service)
    {
        this.service = service;
    }

    public boolean ajouterAnalyse(String idPrelevement, AnalyseLaboratoire a)
    {
        if (a == null || service.trouverPrelevement(idPrelevement).isEmpty())
        {
            return false;
        }
        service.ajouterAnalyse(idPrelevement, a);
        return true;
    }

    public boolean validerAnalyse(String idAnalyse, Expert expert, String conclusion)
    {
        Optional<AnalyseLaboratoire> a = service.trouverAnalyse(idAnalyse);
        if (a.isEmpty() || expert == null) {
            return false;
        }
        a.get().validerAnalyse();
        expert.ajouterResultatAnalyse(idAnalyse, conclusion);
        return true;
    }



}
