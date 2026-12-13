package models;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

public class Expert extends Utilisateur {
private String domaineExpertise ;
private List<String> resultatsValides;
//cette liste contient les rdv de l'expert et plus tard pour vérifier sa disponibilité il faut la parcourir
private final List<LocalDateTime> creneauxOccupes = new ArrayList<>();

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
//les créneaux occupés sont récupéré d'après la liste et on va vérifier s'il est disponible 
public List<LocalDateTime> getCreneauxOccupes() {
    return creneauxOccupes;
}

public void reserverCreneau(LocalDateTime creneau) {
    if (creneau != null && estDisponible(creneau)) {
        creneauxOccupes.add(creneau);
    }
}

public boolean estDisponible(LocalDateTime creneau) {
    if (creneau == null) {
        return false;
    }
    for (LocalDateTime occupe : creneauxOccupes) {
        if (occupe.toLocalDate().equals(creneau.toLocalDate())
                && occupe.getHour() == creneau.getHour()) {
            return false; // L'expert a déjà une analyse prévue ce jour-là à cette heure
        }
    }
    return true; // Disponible
}
//Redéfinition polymorphique de toString()
@Override
public String toString() {
    return "Expert {id='" + id + "', nom='" + nom + " " + prenom
            + "', domaine='" + domaineExpertise + "', validations=" + resultatsValides.size() + "}";
}
}
