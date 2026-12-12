package models.TacheDeDouis;

import models.TacheDeRanim.StatutValidation;   // énumération de Ranim : En_Attente, Validee, Rejetee
import java.time.LocalDateTime;                // pour enregistrer la date et l'heure de création

/**
 * Classe Alerte : représente une alerte environnementale (ex. fumée dense, pollution marine).
 *
 * Règle métier principale : une alerte ne peut être DIFFUSÉE qu'après avoir été VALIDÉE.
 * Cycle de vie : En_Attente -> Validee (puis diffusion possible)
 *                En_Attente -> Rejetee (diffusion interdite)
 *
 * "implements Validable" : la classe s'engage à fournir les trois méthodes
 * du contrat Validable (valider, refuser, getStatutValidation).
 */
public class Alerte implements Validable {

    // ---------- Attributs (privés : on y accède seulement par les méthodes de la classe) ----------
    private String idAlerte;                    // identifiant unique, ex. "AL1"
    private String titre;                       // titre court de l'alerte
    private String message;                     // texte complet diffusé aux destinataires
    private LocalDateTime dateCreation;         // date et heure de création (remplie automatiquement)
    private String zoneConcernee;               // zone géographique touchée (String pour l'instant ;
    // sera remplacée par la classe Localisation quand l'équipe l'aura créée)
    private StatutValidation statutValidation;  // état de validation de l'alerte
    private String motifRefus;                  // raison du refus (vide tant que l'alerte n'est pas refusée)

    // ---------- Constructeur : appelé quand on écrit new Alerte(...) ----------
    public Alerte(String idAlerte, String titre, String message, String zoneConcernee) {
        this.idAlerte = idAlerte;
        this.titre = titre;
        this.message = message;
        this.zoneConcernee = zoneConcernee;
        creerAlerte();   // vérifie les champs, enregistre la date et met l'état initial
    }

    // ---------- Méthodes du diagramme de classes ----------

    // Finalise la création : contrôle des champs obligatoires, date automatique, état initial
    public void creerAlerte() {
        if (titre == null || titre.isBlank() || message == null || message.isBlank()) {
            // On bloque la création si le titre ou le message est vide
            throw new IllegalArgumentException("Le titre et le message sont obligatoires.");
        }
        this.dateCreation = LocalDateTime.now();               // date et heure actuelles
        this.statutValidation = StatutValidation.En_Attente;   // toute alerte démarre "en attente"
    }

    // Méthode de l'interface Validable : l'expert accepte l'alerte
    @Override
    public void valider() {
        verifierEnAttente();                                   // on ne peut traiter qu'une alerte en attente
        this.statutValidation = StatutValidation.Validee;
    }

    // Méthode de l'interface Validable : l'expert refuse l'alerte en donnant un motif
    @Override
    public void refuser(String motif) {
        verifierEnAttente();
        this.statutValidation = StatutValidation.Rejetee;
        this.motifRefus = motif;                               // on garde la raison pour la traçabilité
    }

    // Nom utilisé dans le diagramme de classes : même comportement que valider()
    public void validerAlerte() {
        valider();
    }

    // Diffuse l'alerte : interdit si elle n'est pas validée (règle métier principale)
    public void diffuserAlerte() {
        if (statutValidation != StatutValidation.Validee) {
            throw new IllegalStateException("Une alerte doit être validée avant sa diffusion.");
        }
        // Ici, on ne fait que vérifier l'autorisation.
        // L'envoi des notifications aux destinataires est fait par AlerteService (plus tard).
    }

    // Méthode privée (usage interne) : refuse toute modification si l'alerte est déjà traitée
    private void verifierEnAttente() {
        if (statutValidation != StatutValidation.En_Attente) {
            throw new IllegalStateException("Cette alerte a déjà été traitée.");
        }
    }

    // ---------- Getters (permettent de LIRE les attributs depuis l'extérieur) ----------
    @Override
    public StatutValidation getStatutValidation() { return statutValidation; }  // exigé par Validable

    public String getIdAlerte() { return idAlerte; }
    public String getTitre() { return titre; }
    public String getMessage() { return message; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public String getZoneConcernee() { return zoneConcernee; }
    public String getMotifRefus() { return motifRefus; }

    // Texte affiché quand on met une Alerte dans une liste (ListView JavaFX, console...)
    @Override
    public String toString() {
        return "[" + statutValidation + "] " + titre + " (" + zoneConcernee + ")";
    }
}