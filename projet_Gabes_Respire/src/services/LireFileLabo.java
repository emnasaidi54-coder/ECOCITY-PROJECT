package services;

import java.io.File;

//affiche le contenu de donnees_labo.dat (le fichier est illisible dans un éditeur de texte)
public class LireFileLabo {

    public static void main(String[] args) {
        String chemin = "donnees_labo.dat";
        String idIncident = "INC-TEST-1";   // l'incident dont on veut lire l'historique

        System.out.println("Fichier lu : " + new File(chemin).getAbsolutePath());
        LaboratoireService service = LaboratoireFichier.ouvrir(chemin);

        System.out.println("\n===== PRÉLÈVEMENTS =====");
        service.prelevementsDeIncident(idIncident).forEach(p -> System.out.println(p + "\n"));

        System.out.println("===== ANALYSES =====");
        service.analysesDeIncident(idIncident).forEach(a -> System.out.println(a + "\n"));

        System.out.println("===== ÉVALUATIONS =====");
        service.evaluationsDeIncident(idIncident).forEach(e -> System.out.println(e + "\n"));
    }
}