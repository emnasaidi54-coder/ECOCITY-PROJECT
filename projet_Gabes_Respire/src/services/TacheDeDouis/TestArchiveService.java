package services.TacheDeDouis;

import models.TacheDeDouis.Archive;

public class TestArchiveService {
    public static void main(String[] args) {
        ArchiveService service = new ArchiveService();

        // On archive deux incidents avec les deux motifs
        Archive a1 = service.archiver("INC1", ArchiveService.MOTIF_ALERTE_VALIDEE);
        Archive a2 = service.archiver("INC2", ArchiveService.MOTIF_HISTORIQUE);
        System.out.println(a1);                                      // AR1 | incident INC1 | alerte validée
        System.out.println(a2);                                      // AR2 | incident INC2 | historique opérationnel
        System.out.println("Nombre : " + service.getArchives().size());   // 2

        // Retrouver une archive
        System.out.println(service.trouverParIncident("INC2"));      // AR2 | ...
        System.out.println(service.trouverParReference("AR1"));      // AR1 | ...
        System.out.println(service.trouverParIncident("INC9"));      // null (jamais archivé)

        // Recherche par mot-clé
        System.out.println("Recherche 'inc1' : " + service.rechercher("inc1").size());          // 1
        System.out.println("Recherche 'historique' : " + service.rechercher("historique").size()); // 1
        System.out.println("Recherche vide : " + service.rechercher("").size());                // 2 (tout correspond)

        // Règle : pas deux archives pour le même incident
        try {
            service.archiver("INC1", ArchiveService.MOTIF_HISTORIQUE);
        } catch (IllegalStateException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }

        // Protection : modifier la copie ne change pas le service
        service.getArchives().clear();
        System.out.println("Nombre après clear de la copie : " + service.getArchives().size());  // 2 toujours
    }
}