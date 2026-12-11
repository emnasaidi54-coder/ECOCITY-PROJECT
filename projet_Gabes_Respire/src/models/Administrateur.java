package models;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

public class Administrateur extends Utilisateur {
 private String niveauAcces;
 private List<Utilisateur> utilisateursGeres;

 //Constructeur paramétré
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
 public List<Utilisateur> getUtilisateurGeres() {
	return utilisateursGeres;
 }
 public void ajouterUtilisateur(Utilisateur u) {
	 if (u!= null && ! utilisateursGeres.contains(u)) {
	 utilisateursGeres.add(u);}
	 }
 
public void modifierUtilisateur(String idUtilisateur, String nouveauNom, String nouveauPrenom, String nouveauTelephone) {
    for (Utilisateur u : utilisateursGeres) {
        if (u.getId().equals(idUtilisateur)) {
            u.modifierProfil(nouveauNom, nouveauPrenom, nouveauTelephone);
            break;
        }
    }
}
public boolean desactiverUtilisateur(String idUtilisateur) {
    return utilisateursGeres.removeIf(u -> u.getId().equals(idUtilisateur));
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
public String consulterStatistiques() {
    return "Nombre de comptes gérés : " + utilisateursGeres.size();
}

@Override
public String toString() {
    return "Administrateur {id='" + id + "', nom='" + nom + " " + prenom
            + "', niveauAcces='" + niveauAcces + "', comptesGeres=" + utilisateursGeres.size() + "}";
}
 
}
