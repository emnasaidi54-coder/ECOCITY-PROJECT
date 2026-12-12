package models.TacheDeDouis;

import java.time.LocalDateTime;   // pour enregistrer la date et l'heure d'envoi

/**
 * Classe Notification : message envoyé à un utilisateur pour l'informer
 * de l'évolution de son dossier (signalement reçu, intervention planifiée,
 * alerte diffusée, résultat disponible...).
 *
 * Relation du diagramme de classes : 1 utilisateur reçoit 0..* notifications.
 * Pour rester indépendant de la classe Utilisateur (code d'un autre membre),
 * on mémorise seulement l'identifiant du destinataire (idDestinataire).
 */
public class Notification {

    // ---------- Attributs (privés) ----------
    private String idNotification;      // identifiant unique, ex. "N1"
    private String idDestinataire;      // id de l'utilisateur qui reçoit (correspond à Utilisateur.getId())
    private String titre;               // titre court affiché dans la liste
    private String message;             // texte détaillé de la notification
    private LocalDateTime dateEnvoi;    // date et heure d'envoi (remplie par envoyerNotification)
    private boolean estLue;             // false = non lue, true = déjà lue

    // ---------- Constructeur ----------
    public Notification(String idNotification, String idDestinataire, String titre, String message) {
        // Contrôle des champs obligatoires : on refuse une notification sans destinataire ou sans titre
        if (idDestinataire == null || idDestinataire.isBlank()
                || titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le destinataire et le titre sont obligatoires.");
        }
        this.idNotification = idNotification;
        this.idDestinataire = idDestinataire;
        this.titre = titre;
        this.message = message;
        this.estLue = false;            // une nouvelle notification est toujours non lue
    }

    // ---------- Méthodes du diagramme de classes ----------

    // Marque la notification comme envoyée : enregistre la date et l'heure actuelles
    public void envoyerNotification() {
        this.dateEnvoi = LocalDateTime.now();
    }

    // L'utilisateur a lu la notification : elle ne s'affichera plus comme "non lue"
    public void marquerCommeLue() {
        this.estLue = true;
    }

    // ---------- Getters (lecture des attributs depuis l'extérieur) ----------
    public String getIdNotification() { return idNotification; }
    public String getIdDestinataire() { return idDestinataire; }
    public String getTitre() { return titre; }
    public String getMessage() { return message; }
    public LocalDateTime getDateEnvoi() { return dateEnvoi; }
    public boolean isEstLue() { return estLue; }   // pour un boolean, le getter commence par "is"

    // Texte affiché dans une liste : un point "●" devant les notifications non lues
    @Override
    public String toString() {
        return (estLue ? "" : "● ") + titre + " : " + message;
    }
}