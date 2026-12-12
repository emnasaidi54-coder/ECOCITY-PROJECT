package models;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import models.TacheDeDouis.Notification;

public abstract class Utilisateur implements Notifiable
{
	//declaration des attribus
	
	//protected parce que la classe est abstraite : seules les sous-classes l'appellent via super(...)
	protected String id;
    protected String nom;
    protected String prenom;
    protected String email;
    protected String motDePasseHash;
    protected String telephone;
    protected LocalDateTime dateCreation;
    
	private boolean connecte=false; //statut de connexion
    
	
    
   //constructeur parametre
	protected Utilisateur(String id, String nom, String prenom, String email,String motDePasseHash, String telephone) 
    {
		this.id = id;
		this.nom = nom;
		this.prenom = prenom;
		this.email = email;
		this.motDePasseHash = motDePasseHash;
		this.telephone = telephone;
		this.dateCreation = LocalDateTime.now();
		this.connecte = false;
    }

    //getters
	public String getId() {
		return id;
	}

	public String getNom() {
		return nom;
	}

	public String getPrenom() {
		return prenom;
	}

	public String getEmail() {
		return email;
	}

	public String getMotDePasseHash() {
		return motDePasseHash;
	}

	public String getTelephone() {
		return telephone;
	}

	public LocalDateTime getDateCreation() {
		return dateCreation;
	}
	
	//setters uniquement pour nom prenom et tlp 
	//id, email et motDePasseHash : ils ne doivent pas être modifiables
	
	public void setNom(String nom) {
		this.nom = nom;
	}

	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}

	
	//Méthode 1 : seDeconnecter
	
	public void seDeconnecter() {
	    connecte = false;
	}
	public boolean isConnecte() {
	    return connecte;
	}
	
	//Méthode 2 : seconnecter
	
	public boolean seConnecter(String email, String motDePasseHash)
	{
		if(email==null || motDePasseHash==null)
		{
			connecte = false;
			return false;
		}
		
		if(this.email.equalsIgnoreCase(email) && this.motDePasseHash.equals(motDePasseHash))
		{
			connecte=true;
			return true;
		}
		connecte = false;
		return false;
	}
	
	//methode 3 modifier profile
	//isblank()est vrai si le texte est vide ou ne contient que des espaces
	public void modifierProfil(String nom, String prenom, String telephone) {
		 if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
		        throw new IllegalArgumentException("Nom et prénom obligatoires.");
		    }
	    setNom(nom);
	    setPrenom(prenom);
	    setTelephone(telephone);
	}

	//  1 utilisateur reçoit 0..* notifications
	private List<Notification> notifications = new ArrayList<>();

	@Override
	public void recevoirNotification(Notification notification) {
		if (notification == null) {
			throw new IllegalArgumentException("Notification vide.");
		}
		if (!id.equals(notification.getIdDestinataire())) {
			throw new IllegalArgumentException("Notification destinée à un autre utilisateur.");
		}
		notifications.add(notification);
	}

	public List<Notification> getNotifications() {
		return new ArrayList<>(notifications);   // copie défensive
	}
	
}
