
package models;

public class GestionnaireAcces {
    private static Utilisateur utilisateurConnecte;

    public static void ouvrirSession(Utilisateur u) {
        if (u == null || !u.isConnecte()) {
            throw new IllegalStateException("L'utilisateur doit être authentifié avant d'ouvrir une session.");
        }
        utilisateurConnecte = u;
    }

    public static void fermerSession() {
        if (utilisateurConnecte != null) {
            utilisateurConnecte.seDeconnecter();
            utilisateurConnecte = null;
        }
    }

    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public static String getRoleActuel() {
        if (utilisateurConnecte instanceof Administrateur) {
            return "ADMINISTRATEUR";
        } else if (utilisateurConnecte instanceof Expert) {
            return "EXPERT";
        } else if (utilisateurConnecte instanceof AgentIntervenant) {
            return "AGENT_INTERVENANT";
        } else if (utilisateurConnecte != null) {
            return "CITOYEN";
        }
        return "NON_CONNECTE";
    }

    public static boolean aAccesEspace(String espaceCible) {
        if (utilisateurConnecte == null || !utilisateurConnecte.isConnecte()) {
            return false;
        }
        switch (espaceCible) {
            case "ESPACE_ADMIN":
                return utilisateurConnecte instanceof Administrateur;
            case "ESPACE_EXPERT":
                return utilisateurConnecte instanceof Expert || utilisateurConnecte instanceof Administrateur;
            case "ESPACE_AGENT":
                return utilisateurConnecte instanceof AgentIntervenant || utilisateurConnecte instanceof Administrateur;
            default:
                return false;
        }
    }

    public static void verifierAutorisation(String espaceCible) {
        if (!aAccesEspace(espaceCible)) {
            throw new SecurityException("Accès refusé à " + espaceCible + " pour le rôle " + getRoleActuel());
        }
    }
}