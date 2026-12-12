package tests.TacheDeDouis;

import models.TacheDeDouis.Alerte;
import models.TacheDeDouis.Archive;
import models.TacheDeDouis.Notification;
import services.TacheDeDouis.AlerteService;
import services.TacheDeDouis.ArchiveService;
import services.TacheDeDouis.NotificationService;

import java.util.List;

/**
 * Test regroupé du module 6 (Alertes, Notifications, Archives).
 * Chaque vérification affiche "OK" si le comportement est celui attendu, "ECHEC" sinon.
 * À la fin, on affiche le bilan : combien de tests ont réussi.
 */
public class TestModule6 {

    private static int reussis = 0;   // compteur des tests réussis
    private static int total = 0;     // compteur de tous les tests

    // Vérifie qu'une condition est vraie, et affiche le résultat
    private static void verifier(String nom, boolean condition) {
        total++;
        if (condition) {
            reussis++;
            System.out.println("OK    : " + nom);
        } else {
            System.out.println("ECHEC : " + nom);
        }
    }

    // Vérifie qu'une action lance bien une exception (cas où le refus est le comportement voulu)
    private static void verifierRefus(String nom, Runnable action) {
        boolean refuse = false;
        try {
            action.run();                 // on exécute l'action interdite
        } catch (RuntimeException e) {
            refuse = true;                // l'exception est attendue : tout va bien
        }
        verifier(nom, refuse);
    }

    public static void main(String[] args) {

        // ---------- Alerte ----------
        System.out.println("--- Alerte ---");
        Alerte a = new Alerte("AL1", "Fumée dense", "Fumée près de la zone industrielle", "Gabès Sud");
        verifier("Une nouvelle alerte est En_Attente",
                a.getStatutValidation() == models.TacheDeRanim.StatutValidation.En_Attente);
        verifierRefus("Diffusion refusée avant validation", a::diffuserAlerte);
        a.valider();
        verifier("Alerte validée", a.getStatutValidation() == models.TacheDeRanim.StatutValidation.Validee);
        verifierRefus("Impossible de valider deux fois", a::valider);
        verifierRefus("Titre vide refusé", () -> new Alerte("AL2", "", "Message", "Zone"));

        // ---------- Notification ----------
        System.out.println("--- Notification ---");
        Notification n = new Notification("N1", "U1", "Signalement reçu", "Votre signalement est enregistré");
        verifier("Une nouvelle notification est non lue", !n.isEstLue());
        n.marquerCommeLue();
        verifier("Notification marquée comme lue", n.isEstLue());
        verifierRefus("Destinataire vide refusé", () -> new Notification("N2", "", "Titre", "Message"));

        // ---------- Archive ----------
        System.out.println("--- Archive ---");
        Archive ar = new Archive("AR1", "INC1", "alerte validée");
        ar.archiverDossier();
        verifier("Date d'archivage renseignée", ar.getDateArchivage() != null);
        verifierRefus("Double archivage refusé", ar::archiverDossier);
        verifier("Recherche insensible aux majuscules", ar.correspond("inc1"));
        verifier("Recherche sans résultat", !ar.correspond("zzz"));

        // ---------- NotificationService ----------
        System.out.println("--- NotificationService ---");
        NotificationService ns = new NotificationService();
        ns.envoyer(new Notification("N1", "U1", "Titre 1", "Message 1"));
        ns.envoyer(new Notification("N2", "U1", "Titre 2", "Message 2"));
        ns.envoyer(new Notification("N3", "U2", "Titre 3", "Message 3"));
        verifier("U1 a 2 notifications", ns.getPourUtilisateur("U1").size() == 2);
        verifier("U2 a 1 notification", ns.getPourUtilisateur("U2").size() == 1);
        ns.marquerToutesCommeLues("U1");
        verifier("Aucune notification non lue pour U1", ns.compterNonLues("U1") == 0);
        verifier("Les notifications de U2 ne sont pas touchées", ns.compterNonLues("U2") == 1);

        // ---------- ArchiveService ----------
        System.out.println("--- ArchiveService ---");
        ArchiveService as = new ArchiveService();
        as.archiver("INC1", ArchiveService.MOTIF_ALERTE_VALIDEE);
        as.archiver("INC2", ArchiveService.MOTIF_HISTORIQUE);
        verifier("2 archives enregistrées", as.getArchives().size() == 2);
        verifier("Recherche par incident", as.trouverParIncident("INC2") != null);
        verifier("Incident jamais archivé : null", as.trouverParIncident("INC9") == null);
        verifierRefus("Même incident archivé deux fois refusé",
                () -> as.archiver("INC1", ArchiveService.MOTIF_HISTORIQUE));

        // ---------- AlerteService ----------
        System.out.println("--- AlerteService ---");
        NotificationService ns2 = new NotificationService();
        AlerteService svc = new AlerteService(ns2);
        Alerte al = svc.creer("Pollution marine", "Rejet suspect en mer", "Golfe de Gabès");
        verifierRefus("Diffusion refusée avant validation", () -> svc.diffuser(al, List.of("U1", "U2")));
        verifier("Aucune notification n'est partie", ns2.getPourUtilisateur("U1").isEmpty());
        svc.traiterValidation(al, true, null);              // polymorphisme : on valide via Validable
        svc.diffuser(al, List.of("U1", "U2"));
        verifier("Chaque destinataire reçoit sa notification",
                ns2.getPourUtilisateur("U1").size() == 1 && ns2.getPourUtilisateur("U2").size() == 1);
        verifier("L'alerte est marquée diffusée", svc.estDiffusee(al));
        verifierRefus("Double diffusion refusée", () -> svc.diffuser(al, List.of("U1")));

        Alerte refusee = svc.creer("Odeur suspecte", "Odeur de gaz", "Gabès Nord");
        svc.traiterValidation(refusee, false, "Informations insuffisantes");
        verifierRefus("Alerte refusée : diffusion impossible", () -> svc.diffuser(refusee, List.of("U1")));
        verifier("Le motif du refus est conservé", "Informations insuffisantes".equals(refusee.getMotifRefus()));

        // ---------- Bilan ----------
        System.out.println();
        System.out.println("BILAN : " + reussis + " / " + total + " tests réussis");
    }
}