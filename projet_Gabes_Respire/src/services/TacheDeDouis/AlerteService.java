package services.TacheDeDouis;

import models.TacheDeDouis.Alerte;
import models.TacheDeDouis.Notification;
import models.TacheDeDouis.Validable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service de gestion des alertes environnementales.
 * Il garde la liste des alertes en mémoire, permet de les valider ou de les refuser,
 * et de les diffuser aux destinataires sous forme de notifications.
 *
 * Règle métier principale : une alerte ne peut être diffusée qu'après validation.
 * Cette règle est vérifiée par la classe Alerte (méthode diffuserAlerte) ;
 * le service ne l'oublie jamais : il appelle toujours cette méthode avant d'envoyer.
 *
 * Pour l'instant, pas de base de données : la liste disparaît à l'arrêt du programme.
 */
public class AlerteService {

    // Liste de toutes les alertes. "final" : on ajoute dedans, mais on ne remplace jamais la liste.
    private final List<Alerte> alertes = new ArrayList<>();

    // Mémorise les alertes déjà diffusées (par leur id), pour éviter d'envoyer deux fois les mêmes notifications
    private final Set<String> alertesDiffusees = new HashSet<>();

    // Le service de notifications, nécessaire pour prévenir les destinataires.
    // Il est fourni par l'extérieur (au lieu d'être créé ici) pour que toute l'application partage le même.
    private final NotificationService notificationService;

    // Compteur pour fabriquer des références uniques : AL1, AL2, AL3...
    private int compteur = 1;

    // Constructeur : on reçoit le service de notifications à utiliser
    public AlerteService(NotificationService notificationService) {
        if (notificationService == null) {
            throw new IllegalArgumentException("Le service de notifications est obligatoire.");
        }
        this.notificationService = notificationService;
    }

    // Crée une nouvelle alerte (statut En_Attente) et la conserve.
    // Le constructeur d'Alerte refuse déjà un titre ou un message vide.
    public Alerte creer(String titre, String message, String zoneConcernee) {
        Alerte alerte = new Alerte("AL" + compteur, titre, message, zoneConcernee);
        compteur++;                      // numéro suivant pour la prochaine alerte
        alertes.add(alerte);
        return alerte;
    }

    // Cherche une alerte par son identifiant. Renvoie null si elle n'existe pas.
    public Alerte trouverParId(String idAlerte) {
        for (Alerte a : alertes) {
            if (a.getIdAlerte().equals(idAlerte)) {
                return a;
            }
        }
        return null;
    }

    // Valide ou refuse n'importe quel objet "Validable" : une Alerte aujourd'hui,
    // peut-être une analyse ou une évaluation demain. C'est du POLYMORPHISME :
    // la méthode ne sait pas quel type d'objet elle reçoit, elle utilise seulement le contrat Validable.
    public void traiterValidation(Validable element, boolean accepte, String motif) {
        if (accepte) {
            element.valider();           // chaque classe a sa propre version de valider()
        } else {
            element.refuser(motif);
        }
    }

    // Diffuse une alerte validée : une notification est envoyée à chaque destinataire (liste d'id utilisateurs)
    public void diffuser(Alerte alerte, List<String> idsDestinataires) {
        if (alerte == null) {
            throw new IllegalArgumentException("L'alerte est obligatoire.");
        }
        if (idsDestinataires == null || idsDestinataires.isEmpty()) {
            throw new IllegalArgumentException("Il faut au moins un destinataire.");
        }
        if (alertesDiffusees.contains(alerte.getIdAlerte())) {
            throw new IllegalStateException("Cette alerte a déjà été diffusée.");
        }

        // Règle métier : lance une exception si l'alerte n'est pas validée.
        // Cet appel est fait AVANT d'envoyer quoi que ce soit : si l'alerte est refusée, aucune notification ne part.
        alerte.diffuserAlerte();

        // Une notification par destinataire
        for (String idDestinataire : idsDestinataires) {
            Notification n = new Notification(
                    "N-" + alerte.getIdAlerte() + "-" + idDestinataire,   // id unique : alerte + destinataire
                    idDestinataire,
                    "Alerte : " + alerte.getTitre(),
                    alerte.getMessage());
            notificationService.envoyer(n);
        }
        alertesDiffusees.add(alerte.getIdAlerte());    // on retient que cette alerte est diffusée
    }

    // Indique si une alerte a déjà été diffusée
    public boolean estDiffusee(Alerte alerte) {
        return alertesDiffusees.contains(alerte.getIdAlerte());
    }

    // Renvoie une COPIE de la liste : l'extérieur peut la lire mais pas modifier notre liste interne
    public List<Alerte> getAlertes() {
        return new ArrayList<>(alertes);
    }
}