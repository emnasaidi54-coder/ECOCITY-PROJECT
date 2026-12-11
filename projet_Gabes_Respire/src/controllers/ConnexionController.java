package controllers;
import java.util.ArrayList;
import java.util.List;
import models.Citoyen;

public class ConnexionController {
	
	private List<Citoyen> citoyens;
	private int compteur = 1;
	
	//constructor
	public ConnexionController() {
        citoyens = new ArrayList<>();
        // Compte de test
        citoyens.add(new Citoyen("C001", "Ben Ali", "Sami", "test@gabes.tn",
                "Test1234", "22334455", "Gabès Ville"));
    }
	
	//methode 2=inscription
	public Citoyen inscrire(String nom, String prenom, String email,String motDePasse, String telephone, String adresse)
	{
		if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Nom et prénom obligatoires.");
        }
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
        /*explication du regex:
         \\w:lettre, un chiffre ou _,  [ ... ] un caractère parmi ceux listés,( ... )un groupe*/
        {
            throw new IllegalArgumentException("Email invalide.");
        }
        if (motDePasse == null || motDePasse.length() < 8) {
            throw new IllegalArgumentException("Mot de passe : 8 caractères minimum.");
        }
        if (telephone == null || !telephone.matches("^\\d{8}$"))
        //explication du regex: ^:debut , \\d:0à9 , {8}exactement 8 fois ,$fin 
        {
            throw new IllegalArgumentException("Téléphone invalide (8 chiffres).");
        }
        for (Citoyen c : citoyens) {
            if (c.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("Cette adresse email existe déjà.");
            }
        }
        compteur++;
        String id = String.format("C%03d", compteur);
        //explication du format : c: lettre %:debut 0:completer a gauche avec des 0 3:total des nb chiffre et d un entier 
       
        Citoyen nouveau = new Citoyen(id, nom, prenom, email, motDePasse, telephone, adresse);
        citoyens.add(nouveau);
        return nouveau;
        
	}
	
	//methode 3: connexion 
	// Cherche le citoyen par email, puis délègue à Utilisateur.seConnecter
    public Citoyen connecter(String email, String motDePasse) {
        for (Citoyen c : citoyens) {
            if (c.seConnecter(email,motDePasse)) {
                return c ;
            }
        }
        return null;
    }
	
	

}
