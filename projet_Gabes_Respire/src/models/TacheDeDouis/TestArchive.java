package models.TacheDeDouis;

public class TestArchive {
    public static void main(String[] args) {
        Archive a = new Archive("AR1", "INC1", "alerte validée");
        System.out.println(a);                              // AR1 | incident INC1 | alerte validée
        System.out.println("Date avant : " + a.getDateArchivage());   // null (pas encore archivé)

        a.archiverDossier();
        System.out.println("Date après : " + a.getDateArchivage());   // une date et heure s'affichent

        try {
            a.archiverDossier();                            // deuxième archivage : doit échouer
        } catch (IllegalStateException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }

        System.out.println(a.correspond("inc1"));           // true (majuscules ignorées)
        System.out.println(a.correspond("alerte"));         // true (trouvé dans le motif)
        System.out.println(a.correspond("zzz"));            // false

        try {
            new Archive("AR2", "", "historique opérationnel");   // incident vide
        } catch (IllegalArgumentException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }
    }
}