package models.TacheDeDouis;

// On importe l'énumération créée par Ranim (membre 5), car elle est dans un autre package
import models.TacheDeRanim.StatutValidation;

/**
 * Interface Validable (contrat) : décrit ce que doit savoir faire
 * tout objet qui peut être validé ou refusé avant d'être utilisé.
 * Exemple : une Alerte ne peut être diffusée qu'après validation.
 *
 * Une interface ne contient pas le code des méthodes : ce sont les classes
 * qui l'implémentent (avec "implements Validable") qui l'écrivent.
 */
public interface Validable {

    // Passe l'objet à l'état VALIDEE
    void valider();

    // Passe l'objet à l'état REJETEE et conserve le motif du refus
    void refuser(String motif);

    // Permet de lire l'état actuel : EN_ATTENTE, VALIDEE ou REJETEE
    StatutValidation getStatutValidation();
}