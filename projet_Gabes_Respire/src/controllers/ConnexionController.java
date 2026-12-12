package controllers;
import java.util.ArrayList;
import javafx.scene.Scene;     
import javafx.stage.Stage; 
import java.util.List;
import models.Citoyen;
import views.ConnexionView;

//ConnexionController vérifie et crée le compte du citoyen
public class ConnexionController {
	
	private List<Citoyen> citoyens;
	private int compteur = 1;

//interface graphique
	  private Stage stage;            
	  private ConnexionView view;
	
	
	public ConnexionController(Stage stage) {
		this.stage=stage;
		this.view=new ConnexionView();
        
		citoyens = new ArrayList<>();
        // Compte de test
        citoyens.add(new Citoyen("C001", "Ben Ali", "Sami", "test@gabes.tn",
                "Test1234", "22334455", "Gabès Ville"));
        
        //clic sur "Se connecter"
        view.getBoutonConnexion().setOnAction(e -> onConnexion());
      //clic sur "Créer un compte"
        view.getLienInscription().setOnAction(e ->
        new InscriptionController(stage, this).afficher());
	}
	
//methode1:affiche l'écran de connexion
	public void afficher() {
        stage.setScene(new Scene(view.getRoot(), 400, 350));
        stage.setTitle("Gabès Respire - Connexion");
        stage.show();
    }
	
//methode 3:réaction au clic sur "Se connecter"
	
	private void onConnexion() {
        Citoyen c = connecter(view.getEmail(), view.getMotDePasse());
        if (c != null) {
            view.afficherErreur("Connecté : " + c.getPrenom());
            // TODO : ouvrir ProfilController quand il existera
        } else {
            view.afficherErreur("Email ou mot de passe incorrect.");
        }
    }
	
//methode 3=inscription
	public Citoyen inscrire(String nom, String prenom, String email,String motDePasse, String telephone, String adresse)
	{
		if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Nom et prénom obligatoires.");
        }
        
		if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
        /*explication du regex:\\w:lettre, un chiffre ou _,  [ ... ] un caractère parmi ceux listés,( ... )un groupe*/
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
        
        for (Citoyen c : citoyens) 
        {
            if (c.getEmail().equalsIgnoreCase(email)){throw new IllegalArgumentException("Cette adresse email existe déjà.");}
        }
        compteur++;
        
        String id = String.format("C%03d", compteur);
        //explication du format : c: lettre %:debut 0:completer a gauche avec des 0 3:total des nb chiffre et d un entier 
       
        Citoyen nouveau = new Citoyen(id, nom, prenom, email, motDePasse, telephone, adresse);
        citoyens.add(nouveau);
        return nouveau;   
	}
	

//methode 4: connexion 
	// Cherche le citoyen par email, puis délègue à Utilisateur.seConnecter
    public Citoyen connecter(String email, String motDePasse) {
        for (Citoyen c : citoyens) 
        {
            if (c.seConnecter(email,motDePasse)) {return c ;}
        }
        return null;
    }
    

}
