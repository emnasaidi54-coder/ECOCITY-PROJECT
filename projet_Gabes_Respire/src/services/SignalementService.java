package services;

import models.Signalement;
import models.StatutSignalement;

import java.util.ArrayList;

public interface SignalementService {
    void ajouterSignalement(String type);
    void ajouterSignalement(Signalement s);
    Signalement rechercherSignalement(String id);
    ArrayList<Signalement> filtrerParStatut(StatutSignalement statut);
    void listerSignalement(ArrayList<Signalement> liste);
    ArrayList<Signalement> afficherSignalementParType(String type);
    ArrayList<Signalement> getSignalementsParCitoyen(String idCitoyen);

}
