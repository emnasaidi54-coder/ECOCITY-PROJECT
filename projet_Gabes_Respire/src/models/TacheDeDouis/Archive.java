package models.TacheDeDouis;

import java.time.LocalDateTime;   // pour enregistrer la date et l'heure d'archivage

/**
 * Classe Archive : conserve le dossier d'un incident traité, pour assurer
 * la traçabilité (retrouver plus tard ce qui s'est passé et pourquoi).
 *
 * Relation du diagramme de classes : 1 incident est conservé dans 0..1 archive.
 * Pour rester indépendant de la classe Incident (code d'un autre membre),
 * on mémorise seulement son identifiant (idIncident).
 *
 * Deux motifs d'archivage possibles (d'après la séquence "Archiver un dossier") :
 *  - "alerte validée"          : dossier renforcé
 *  - "historique opérationnel" : dossier simple (niveau Normal ou Vigilance)
 */
public class Archive {

    // ---------- Attributs (privés) ----------
    private String idArchive;            // référence unique de l'archive, ex. "AR1"
    private String idIncident;           // identifiant de l'incident archivé (correspond à Incident.idIncident)
    private LocalDateTime dateArchivage; // date et heure d'archivage (remplie par archiverDossier)
    private String motifArchivage;       // raison de l'archivage (voir les deux motifs ci-dessus)

    // ---------- Constructeur ----------
    public Archive(String idArchive, String idIncident, String motifArchivage) {
        // Contrôle des champs obligatoires : sans incident ni motif, l'archive n'a pas de sens
        if (idIncident == null || idIncident.isBlank()
                || motifArchivage == null || motifArchivage.isBlank()) {
            throw new IllegalArgumentException("L'incident et le motif d'archivage sont obligatoires.");
        }
        this.idArchive = idArchive;
        this.idIncident = idIncident;
        this.motifArchivage = motifArchivage;
    }

    // ---------- Méthodes du diagramme de classes ----------

    // Archive le dossier : enregistre la date et l'heure actuelles
    public void archiverDossier() {
        if (dateArchivage != null) {
            // On ne peut pas archiver deux fois : le dossier est déjà conservé
            throw new IllegalStateException("Ce dossier est déjà archivé.");
        }
        this.dateArchivage = LocalDateTime.now();
    }

    // Consulter une archive : on renvoie l'archive elle-même (pour afficher ses détails)
    public Archive consulterArchive() {
        return this;
    }

    // Recherche : indique si cette archive correspond au mot saisi par l'utilisateur.
    // La recherche dans toute la liste des archives sera faite plus tard dans ArchiveService :
    // il appellera cette méthode pour chaque archive.
    public boolean correspond(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return true;                                   // mot vide : tout correspond
        }
        String mot = motCle.toLowerCase();                 // on ignore les majuscules/minuscules
        return idArchive.toLowerCase().contains(mot)
                || idIncident.toLowerCase().contains(mot)
                || motifArchivage.toLowerCase().contains(mot);
    }

    // ---------- Getters (lecture des attributs depuis l'extérieur) ----------
    public String getIdArchive() { return idArchive; }
    public String getIdIncident() { return idIncident; }
    public LocalDateTime getDateArchivage() { return dateArchivage; }
    public String getMotifArchivage() { return motifArchivage; }

    // Texte affiché dans une liste (ListView JavaFX, console...)
    @Override
    public String toString() {
        return idArchive + " | incident " + idIncident + " | " + motifArchivage;
    }
}