package services.TacheDeDouis;

import models.TacheDeDouis.Alerte;
import java.util.List;

public class TestAlerteService {
    public static void main(String[] args) {
        NotificationService ns = new NotificationService();
        AlerteService service = new AlerteService(ns);

        Alerte a1 = service.creer("Fumée dense", "Fumée près de la zone industrielle", "Gabès Sud");
        System.out.println(a1);                                       // [En_Attente] Fumée dense (Gabès Sud)

        // 1) Diffusion avant validation : refusée
        try {
            service.diffuser(a1, List.of("U1", "U2"));
        } catch (IllegalStateException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }
        System.out.println("Notifs U1 : " + ns.getPourUtilisateur("U1").size());   // 0 (rien n'est parti)

        // 2) Validation (via le polymorphisme) puis diffusion
        service.traiterValidation(a1, true, null);
        System.out.println(a1);                                       // [Validee] ...
        service.diffuser(a1, List.of("U1", "U2"));
        System.out.println("Notifs U1 : " + ns.getPourUtilisateur("U1").size());   // 1
        System.out.println("Notifs U2 : " + ns.getPourUtilisateur("U2").size());   // 1
        System.out.println("Notifs U3 : " + ns.getPourUtilisateur("U3").size());   // 0
        System.out.println("Diffusée : " + service.estDiffusee(a1));               // true

        // 3) Double diffusion : refusée
        try {
            service.diffuser(a1, List.of("U1"));
        } catch (IllegalStateException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }

        // 4) Alerte refusée : ni validation, ni diffusion possibles
        Alerte a2 = service.creer("Odeur suspecte", "Odeur de gaz signalée", "Gabès Nord");
        service.traiterValidation(a2, false, "Informations insuffisantes");
        System.out.println(a2 + " | motif : " + a2.getMotifRefus());
        try {
            service.diffuser(a2, List.of("U1"));
        } catch (IllegalStateException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }
        try {
            a2.valider();
        } catch (IllegalStateException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }

        // 5) Recherche et destinataires vides
        System.out.println(service.trouverParId("AL2"));              // [Rejetee] Odeur suspecte (Gabès Nord)
        System.out.println(service.trouverParId("AL9"));              // null
        try {
            service.diffuser(a1, List.of());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }
    }
}