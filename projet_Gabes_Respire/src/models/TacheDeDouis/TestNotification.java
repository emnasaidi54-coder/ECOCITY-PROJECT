package models.TacheDeDouis;

public class TestNotification {
    public static void main(String[] args) {
        Notification n = new Notification("N1", "U1", "Signalement reçu", "Votre signalement est enregistré");
        System.out.println(n);                      // ● Signalement reçu : Votre signalement est enregistré

        n.envoyerNotification();
        System.out.println("Date d'envoi : " + n.getDateEnvoi());   // une date et heure s'affichent

        n.marquerCommeLue();
        System.out.println(n);                      // Signalement reçu : ... (sans le point)

        try {
            new Notification("N2", "", "Titre", "Message");   // destinataire vide
        } catch (IllegalArgumentException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }
    }
}