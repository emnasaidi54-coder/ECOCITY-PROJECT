package controllers;
// reçoit la demande de l'écran "créer un prélèvement", applique les règles,
// crée l'objet Prelevement et le range.

import models.Incident;
import models.StatutIncident;
import models.TacheDeRanim.Prelevement;
import services.LaboratoireService;

import java.time.LocalDateTime;

public class PrelevementController
{
    private final LaboratoireService service;
//constructeur
    public PrelevementController(LaboratoireService service)
    {
        this.service = service;
    }
// créer un prélèvement pour un incident.
//RENVOIE : le prélèvement créé, ou null si l'incident est déjà résolu (action refusée sans erreur)
    public Prelevement creer(Incident incident, String id, String type, String description)
    {
        if (incident.getEtatIncident() == StatutIncident.RESOLU)
        {
            return null;
        }
        if (service.trouverPrelevement(id == null ? "" : id.trim()).isPresent())
        {
            throw new IllegalStateException("Cet identifiant de prélèvement existe déjà");
        }
        Prelevement p = new Prelevement(id, type, LocalDateTime.now(), incident.getSignalement().getLocalisation(), description);
        service.ajouterPrelevement(incident.getIdIncident(), p);
        incident.ajouterHistorique("Prélèvement " + id + " ajouté");
        return p;
    }
}
