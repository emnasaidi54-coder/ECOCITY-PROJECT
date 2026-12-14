package services;

import models.*;

import java.util.ArrayList;

public class GestionnaireSignalement implements SignalementService{
    // liste de tous les signalements (polymorphiques) : elle contient des objets de types différents
    private ArrayList<Signalement> signalements = new ArrayList<>();
    // Instance unique partagée entre tous les contrôleurs JavaFX
    private static final GestionnaireSignalement INSTANCE = new GestionnaireSignalement();

    public static GestionnaireSignalement getInstance() {
        return INSTANCE;
    }
    @Override
    public void ajouterSignalement(String type) {
        Signalement s = null;
        if (type.equalsIgnoreCase("air")) {
            s = new SignalementAir();
        } else if (type.equalsIgnoreCase("marin")) {
            s = new SignalementMarin();
        } else if (type.equalsIgnoreCase("alimentaire")) {
            s = new SignalementSecuriteAlimentaire();
        } else {
            System.out.println("Type de signalement invalide !");
            return;
        }
        // contrôle : l'identifiant ne doit pas déjà exister
        if (rechercherSignalement(s.getIdSignalement()) != null) {
            System.out.println("Cet identifiant existe déjà !");
            return;
        }
        signalements.add(s);
        System.out.println("Signalement ajouté avec succès !");
    }

    @Override
    public void ajouterSignalement(Signalement s) {
        if (s == null) {
            System.out.println("Signalement invalide !");
            return;
        }
        if (rechercherSignalement(s.getIdSignalement()) != null) {
            System.out.println("Cet identifiant existe déjà !");
            return;
        }
        signalements.add(s);
        System.out.println("Signalement ajouté avec succès !");
    }

    @Override
    public Signalement rechercherSignalement(String id) {
        for (Signalement s : signalements) {
            if (s.getIdSignalement().equals(id)) {
                return s;
            }
        }
        return null; // aucun signalement avec cet identifiant
    }

    @Override
    public ArrayList<Signalement> filtrerParStatut(StatutSignalement statut) {
        ArrayList<Signalement> resultat = new ArrayList<>();
        for (Signalement s : signalements) {
            if (s.getStatut() == statut) {
                resultat.add(s);
            }
        }
        return resultat;
    }

    @Override
    public void listerSignalement(ArrayList<Signalement> liste) {
        if (liste == null || liste.isEmpty()) {
            System.out.println("Aucun signalement à afficher.");
            return;
        }
        for (Signalement s : liste) {
            System.out.println(s);
        }
    }


    @Override
    public ArrayList<Signalement> afficherSignalementParType(String type) {
        ArrayList<Signalement> resultat = new ArrayList<>();
        for (Signalement s : signalements) {
            // instanceof teste le type réel de l'objet rangé dans la liste
            if ((type.equalsIgnoreCase("air") && s instanceof SignalementAir)
                    || (type.equalsIgnoreCase("marin") && s instanceof SignalementMarin)
                    || (type.equalsIgnoreCase("alimentaire") && s instanceof SignalementSecuriteAlimentaire)) {
                resultat.add(s);
            }
        }
        return resultat;
    }

    @Override
    public ArrayList<Signalement> getSignalementsParCitoyen(String idCitoyen) {
        ArrayList<Signalement> resultat = new ArrayList<>();
        if (idCitoyen == null || idCitoyen.isBlank()) {
            return resultat;
        }
        for (Signalement s : signalements) {
            if (idCitoyen.equals(s.getIdCitoyen())) {
                resultat.add(s);
            }
        }
        return resultat;
    }

    //Afficher tous les signalement
    public ArrayList<Signalement> getSignalements() {
        return signalements;
    }
}
