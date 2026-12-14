package services.TacheDeDouis;

import models.TacheDeDouis.Notification;   // la classe qu'on gère
import java.util.ArrayList;
import java.util.List;

/**
 * Service de gestion des notifications.
 * Il garde en mémoire la liste de toutes les notifications envoyées
 * et permet de retrouver celles d'un utilisateur donné.
 *
 * Pour l'instant il n'y a pas de base de données : la liste disparaît quand le programme s'arrête.
 * À l'intégration, ce service pourra être relié à la vraie base sans changer les écrans.
 */
public class NotificationService {

    // Liste de toutes les notifications (de tous les utilisateurs).
    // "final" : on ne remplace jamais la liste elle-même, on ajoute seulement dedans.
    private final List<Notification> notifications = new ArrayList<>();
    // la on a créé une instance notification qui sera partagée entre : admin , expert et agent pour que chacun ait sa boîte de notif propre à lui
    private static final NotificationService INSTANCE = new NotificationService();

    public static NotificationService getInstance() {
        return INSTANCE;
    }

    // Envoie une notification : enregistre sa date d'envoi puis l'ajoute à la liste
    public void envoyer(Notification notification) {
        if (notification == null) {
            throw new IllegalArgumentException("La notification ne peut pas être vide.");
        }
        notification.envoyerNotification();   // enregistre la date et l'heure d'envoi
        notifications.add(notification);      // on la conserve
    }

    // Renvoie uniquement les notifications destinées à un utilisateur (identifié par son id)
    public List<Notification> getPourUtilisateur(String idUtilisateur) {
        List<Notification> resultat = new ArrayList<>();
        for (Notification n : notifications) {
            if (n.getIdDestinataire().equals(idUtilisateur)) {
                resultat.add(n);
            }
        }
        return resultat;
    }

    // Compte les notifications NON LUES d'un utilisateur (utile pour afficher un badge, ex. "3")
    public int compterNonLues(String idUtilisateur) {
        int compteur = 0;
        for (Notification n : getPourUtilisateur(idUtilisateur)) {
            if (!n.isEstLue()) {
                compteur++;
            }
        }
        return compteur;
    }

    // Marque toutes les notifications d'un utilisateur comme lues (bouton "Tout marquer comme lu")
    public void marquerToutesCommeLues(String idUtilisateur) {
        for (Notification n : getPourUtilisateur(idUtilisateur)) {
            n.marquerCommeLue();
        }
    }
}