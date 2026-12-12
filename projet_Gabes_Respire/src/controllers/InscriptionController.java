package controllers;
import javafx.scene.Scene;	//contenu affiché dans une fenêtre JavaFX.
import javafx.stage.Stage;	//la fenêtre principale
import models.Citoyen;
import views.InscriptionView;

//InscriptionController récupère les informations et gère les actions.
public class InscriptionController 
{
	private Stage stage;
	private  ConnexionController connexionController;
	private InscriptionView view;
	
//constructor
	public InscriptionController(Stage stage, ConnexionController connexionController) {
		this.stage = stage;
		this.connexionController = connexionController;
		this.view = new InscriptionView(); //creation de linterface
		
		//clique sur le bouton / lien la méthode sera exécutée , e:represente levenement -> : executer 
		view.getBoutonInscription().setOnAction(e -> inscrire());
		view.getLienConnexion().setOnAction(e -> retourConnexion());
	}
	
//afficher la page d'inscription
	public void afficher() 
	{ 
	    stage.setScene(new Scene(view.getRoot(), 400, 550));//creation d'une nouvelle scéne avec le conteneur , 400 largeur 5OO hauteur
	    stage.setTitle("Gabès Respire - Inscription");
	    stage.show();//afficher
	}

//gèrer l'inscription du citoyen
	private void inscrire() 
	{
		if (!view.getMotDePasse().equals(view.getConfirmation())) {
		    view.afficherErreur("Les mots de passe ne correspondent pas.");
		    return;
		}
		
		//exécuter l'inscription
		try 
		{
            Citoyen c = connexionController.inscrire( view.getNom(), view.getPrenom(), view.getEmail(),
                    view.getMotDePasse(), view.getTelephone(), view.getAdresse());
            
            view.afficherSucces("Compte créé : " + c.getPrenom() + " (" + c.getId() + ")");
        } 
		
		catch (IllegalArgumentException ex) {
            view.afficherErreur(ex.getMessage());
        }
	}
	
	private void retourConnexion() 
	{
		connexionController.afficher();
	}
	

	

	

}
