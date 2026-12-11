package models;
import java.util.ArrayList;
import java.util.List;


public class Citoyen extends Utilisateur{
	private String adresse;
	
	//un citoyen peut créer plusieurs signalements (1 → 0..* Signalement).
	private List<Signalement> signalements;

	public Citoyen(String id, String nom, String prenom, String email, String motDePasseHash, String telephone,String adresse) {
		super(id, nom, prenom, email, motDePasseHash, telephone);
		this.signalements=new ArrayList<>();
		this.adresse = adresse;
		
	}
	
//getter et setter de adresse
	public String getAdresse() {
		return adresse;
	}

	public void setAdresse(String adresse) {
		this.adresse = adresse;
	}
	
//methode1 : consulter les Signalements
	public List<Signalement> consulterSignalements() {
	    return new ArrayList<>(signalements);
	    //retourne une copie de la liste pour éviter qu'un autre objet puisse modifier directement la liste interne du citoyen
	}
	
	
//methode2: ajouter un signalement
	public void creerSignalement(Signalement signalement) {

	    if (signalement == null) {
	        throw new IllegalArgumentException("Le signalement ne peut pas être vide");
	    }

	    signalements.add(signalement);
	}
	
//methode 3 : suivre le signalemnt apartie de l'id 
	public StatutSignalement suivreSignalement(String idSignalement) {
	    for (Signalement s : signalements) {
	        if (s.getIdSignalement().equals(idSignalement)) {
	            return s.getStatut();
	        }
	    }
	    throw new IllegalArgumentException("Signalement introuvable : " + idSignalement);
	}
	
//plus methode 4 (nexiste pas en diagrame de classe) : supprimer un nouveau sghnalement (pas en cours de traitement)
	public void supprimerSignalement(String idSignalement) {
	    Signalement trouve = null;
	    for (Signalement s : signalements) {
	        if (s.getIdSignalement().equals(idSignalement)) {
	            trouve = s;
	            break;
	        }
	    }

	    if (trouve == null) {
	        throw new IllegalArgumentException("Signalement introuvable : " + idSignalement);
	    }
	    if (trouve.getStatut() != StatutSignalement.NOUVEAU) {
	        throw new IllegalStateException("Suppression impossible : le signalement est déjà " + trouve.getStatut());
	    }
	    signalements.remove(trouve);
	}
}
