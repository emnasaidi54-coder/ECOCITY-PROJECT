package services.TacheDeDouis;

import models.TacheDeDouis.Notification;

public class TestNotificationService {
    public static void main(String[] args) {
        NotificationService service = new NotificationService();

        // On envoie 2 notifications à U1 et 1 à U2
        service.envoyer(new Notification("N1", "U1", "Signalement reçu", "Votre signalement est enregistré"));
        service.envoyer(new Notification("N2", "U1", "Intervention planifiée", "Visite prévue demain"));
        service.envoyer(new Notification("N3", "U2", "Alerte", "Fumée dense à Gabès Sud"));

        System.out.println("Notifications de U1 : " + service.getPourUtilisateur("U1").size());  // 2
        System.out.println("Notifications de U2 : " + service.getPourUtilisateur("U2").size());  // 1
        System.out.println("Non lues de U1 : " + service.compterNonLues("U1"));                  // 2

        // U1 lit sa première notification
        service.getPourUtilisateur("U1").get(0).marquerCommeLue();
        System.out.println("Non lues de U1 : " + service.compterNonLues("U1"));                  // 1

        service.marquerToutesCommeLues("U1");
        System.out.println("Non lues de U1 : " + service.compterNonLues("U1"));                  // 0
        System.out.println("Non lues de U2 : " + service.compterNonLues("U2"));                  // 1 (non touchée)

        try {
            service.envoyer(null);                      // notification vide : doit échouer
        } catch (IllegalArgumentException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }
    }
}