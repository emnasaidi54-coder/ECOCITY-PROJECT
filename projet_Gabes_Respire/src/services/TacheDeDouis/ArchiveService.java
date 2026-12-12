package services.TacheDeDouis;

import models.TacheDeDouis.Archive;   // la classe qu'on gère
import java.util.ArrayList;
import java.util.List;

/**
 * Service de gestion des archives.
 * Il garde en mémoire la liste des dossiers archivés, permet d'archiver
 * un incident traité, de retrouver une archive et de faire une recherche.
 *
 * Règle métier (diagramme de classes) : 1 incident -> 0..1 archive.
 * Un même incident ne peut donc pas être archivé deux fois.
 *
 * Pour l'instant, pas de base de données : la liste disparaît à l'arrêt du programme.
 */
public class ArchiveService {

    // Les deux motifs d'archivage prévus dans la séquence "Archiver un dossier".
    // "static final" : des constantes, partagées et jamais modifiées.
    public static final String MOTIF_ALERTE_VALIDEE = "alerte validée";                // dossier renforcé
    public static final String MOTIF_HISTORIQUE = "historique opérationnel";           // niveau Normal ou Vigilance

    // Liste de toutes les archives. "final" : on ajoute dedans, mais on ne remplace jamais la liste.
    private final List<Archive> archives = new ArrayList<>();

    // Compteur pour fabriquer des références uniques : AR1, AR2, AR3...
    private int compteur = 1;

    // Archive le dossier d'un incident et renvoie l'archive créée
    public Archive archiver(String idIncident, String motif) {
        // Règle : un incident ne s'archive qu'une seule fois
        if (trouverParIncident(idIncident) != null) {
            throw new IllegalStateException("L'incident " + idIncident + " est déjà archivé.");
        }
        // Le constructeur d'Archive refuse déjà un incident ou un motif vide
        Archive archive = new Archive("AR" + compteur, idIncident, motif);
        compteur++;                      // on passe au numéro suivant pour la prochaine archive
        archive.archiverDossier();       // enregistre la date et l'heure d'archivage
        archives.add(archive);           // on conserve l'archive
        return archive;
    }

    // Cherche l'archive d'un incident précis. Renvoie null s'il n'est pas archivé.
    public Archive trouverParIncident(String idIncident) {
        for (Archive a : archives) {
            if (a.getIdIncident().equals(idIncident)) {
                return a;
            }
        }
        return null;
    }

    // Cherche une archive par sa référence (ex. "AR1"). Renvoie null si elle n'existe pas.
    public Archive trouverParReference(String idArchive) {
        for (Archive a : archives) {
            if (a.getIdArchive().equals(idArchive)) {
                return a;
            }
        }
        return null;
    }

    // Recherche par mot-clé : on demande à chaque archive si elle correspond (méthode correspond d'Archive)
    public List<Archive> rechercher(String motCle) {
        List<Archive> resultat = new ArrayList<>();
        for (Archive a : archives) {
            if (a.correspond(motCle)) {
                resultat.add(a);
            }
        }
        return resultat;
    }

    // Renvoie une COPIE de la liste : l'extérieur peut la lire mais ne peut pas
    // modifier directement notre liste interne (protection des données)
    public List<Archive> getArchives() {
        return new ArrayList<>(archives);
    }
}