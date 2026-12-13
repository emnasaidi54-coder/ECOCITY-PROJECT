package models;

import java.util.ArrayList;
import java.util.List;

public class Administrateur extends Utilisateur {
    private String niveauAcces;
    private List<Utilisateur> utilisateursGeres;
    private final List<Utilisateur> utilisateursDesactives = new ArrayList<>();

    // Constructeur paramétré
    public Administrateur(String id, String nom, String prenom, String email,
                          String motDePasseHash, String telephone, String niveauAcces) {
        super(id, nom, prenom, email, motDePasseHash, telephone);
        this.niveauAcces = niveauAcces;
        this.utilisateursGeres = new ArrayList<>();
    }

    public String getNiveauAcces() {
        return niveauAcces;
    }

    public void setNiveauAcces(String niveauAcces) {
        this.niveauAcces = niveauAcces;
    }

    public List<Utilisateur> getUtilisateursGeres() {
        return utilisateursGeres;
    }

    public List<Utilisateur> getUtilisateursDesactives() {
        return utilisateursDesactives;
    }

    // Ajouter un utilisateur actif à la liste gérée
    public void ajouterUtilisateur(Utilisateur u) {
        if (u != null && !utilisateursGeres.contains(u) && !utilisateursDesactives.contains(u)) {
            utilisateursGeres.add(u);
        }
    }

    // Modifier le profil d'un utilisateur actif
    public void modifierUtilisateur(String idUtilisateur, String nouveauNom, String nouveauPrenom, String nouveauTelephone) {
        for (Utilisateur u : utilisateursGeres) {
            if (u.getId().equals(idUtilisateur)) {
                u.modifierProfil(nouveauNom, nouveauPrenom, nouveauTelephone);
                break;
            }
        }
    }

    // Désactiver : retire de utilisateursGeres et déplace vers utilisateursDesactives
    public boolean desactiverUtilisateur(String idUtilisateur) {
        for (int i = 0; i < utilisateursGeres.size(); i++) {
            Utilisateur u = utilisateursGeres.get(i);
            if (u.getId().equals(idUtilisateur)) {
                utilisateursGeres.remove(i);
                if (!utilisateursDesactives.contains(u)) {
                    utilisateursDesactives.add(u);
                }
                return true;
            }
        }
        return false;
    }

    // Réactiver : retire de utilisateursDesactives et rajoute dans utilisateursGeres
    public boolean reactiverUtilisateur(String idUtilisateur) {
        for (int i = 0; i < utilisateursDesactives.size(); i++) {
            Utilisateur u = utilisateursDesactives.get(i);
            if (u.getId().equals(idUtilisateur)) {
                utilisateursDesactives.remove(i);
                if (!utilisateursGeres.contains(u)) {
                    utilisateursGeres.add(u);
                }
                return true;
            }
        }
        return false;
    }

    public boolean estCompteActif(String idUtilisateur) {
        for (Utilisateur u : utilisateursGeres) {
            if (u.getId().equals(idUtilisateur)) {
                return true;
            }
        }
        return false;
    }

    public String gererRoles(Utilisateur u) {
        if (u instanceof Administrateur) {
            return "ADMINISTRATEUR";
        } else if (u instanceof Expert) {
            return "EXPERT";
        } else if (u instanceof AgentIntervenant) {
            return "AGENT_INTERVENANT";
        }
        return "CITOYEN";
    }

    // Statistiques détaillées (actifs, inactifs, total)
    public int getNombreUtilisateursActifs() {
        return utilisateursGeres.size();
    }

    public int getNombreUtilisateursInactifs() {
        return utilisateursDesactives.size();
    }

    public String consulterStatistiques() {
        int actifs = getNombreUtilisateursActifs();
        int inactifs = getNombreUtilisateursInactifs();
        int total = actifs + inactifs;
        return "Statistiques comptes -> Total : " + total
                + " | Actifs : " + actifs
                + " | Inactifs : " + inactifs;
    }

    @Override
    public String toString() {
        return "Administrateur {id='" + id + "', nom='" + nom + " " + prenom
                + "', niveauAcces='" + niveauAcces
                + "', actifs=" + utilisateursGeres.size()
                + ", inactifs=" + utilisateursDesactives.size() + "}";
    }
}