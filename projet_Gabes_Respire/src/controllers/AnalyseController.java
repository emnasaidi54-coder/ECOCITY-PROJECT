package controllers;

import models.TacheDeRanim.AnalyseLaboratoire;
import services.LaboratoireService;

import java.time.LocalDateTime;

public class AnalyseController {
    private final LaboratoireService service;

    public AnalyseController(LaboratoireService service) {
        if (service == null) throw new IllegalArgumentException("service obligatoire");
        this.service = service;
    }

}
