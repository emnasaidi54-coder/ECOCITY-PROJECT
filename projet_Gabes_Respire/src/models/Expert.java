package models;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

public class Expert extends Utilisateur {
private String domaineExpertise ;
private List<String> resultatsValides;

//Constructeur paramétré
public Expert(String id, String nom, String prenom, String email,
              String motDePasseHash, String telephone, String domaineExpertise) {
    super(id, nom, prenom, email, motDePasseHash, telephone);
    this.domaineExpertise = domaineExpertise;
    this.resultatsValides = new ArrayList<>();
}

public String getDomaineExpertise() {
	return domaineExpertise;
}
public void setDomaineExpertise(String domaineExpertise) {
	this.domaineExpertise = domaineExpertise;
}
public List<String> getResultatsValides() {
	return resultatsValides;
}
public void analyserIncident (String idIncident) {
	System.out.println("Expert "+ getNom() + " (" + domaineExpertise +") analyse l'incident : " + idIncident );
}
public void ajouterResultatAnalyse (String idAnalyse, String Conclusion) {
	this.resultatsValides.add(idAnalyse + 15+" -> "+ Conclusion);
}
public String evaluerRisque( String idIncident , double valeurMesuree, double seuilCritique) {
	if (valeurMesuree >= seuilCritique ) {
		return "ALERTE";}
	else if (valeurMesuree >= seuilCritique *0.7) {return "VIGILANCE";}
	return "NORMAL";
}
public boolean validerResultat(String idAnalyse) {
	System.out.println("Résultat " + idAnalyse + " officiellement validé par l'expert " + getNom());
    return true;
}
//Redéfinition polymorphique de toString()
@Override
public String toString() {
    return "Expert {id='" + id + "', nom='" + nom + " " + prenom
            + "', domaine='" + domaineExpertise + "', validations=" + resultatsValides.size() + "}";
}
}
