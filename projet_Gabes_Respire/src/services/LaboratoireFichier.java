package services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

// Comme LaboratoireMemoire, mais tout est enregistré dans un fichier.
//ala réouverture de l'application, l'historique (prélèvements, analyses, évaluations) est retrouvé.

public class LaboratoireFichier extends LaboratoireMemoire
{

    private final String chemin;   // ex. "donnees_labo.dat"

    private LaboratoireFichier(String chemin)
    {
        this.chemin = chemin;
    }

    // Ouvre le fichier s'il existe, sinon démarre avec un stockage vide
    public static LaboratoireFichier ouvrir(String chemin)
    {
        File fichier = new File(chemin);
        if (fichier.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fichier))) {
                return (LaboratoireFichier) in.readObject();
            } catch (Exception e) {
                System.out.println("Lecture impossible, on repart de zéro : " + e.getMessage());
            }
        }
        return new LaboratoireFichier(chemin);
    }

    @Override
    public void sauvegarder()
    {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(chemin)))
        {
            out.writeObject(this);
        } catch (IOException e)
        {
            System.out.println("Sauvegarde impossible : " + e.getMessage());
        }
    }
}
