package models;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

public class AgentIntervenant extends Utilisateur  {
// les attribus propres de l'agent intervenant 
	private String specialite;
	private List<String> interventionsAssignees;
	
	
	public String getSpecialite() {
		return specialite;
	}
	public void setSpecialite(String specialite) {
		this.specialite = specialite;
	}
	public List<String> getInterventionsAssignees() {
		return interventionsAssignees;
	}
	
	public String planifierIntervention (String idSignalement , boolean infosCompletes) {
		String intervention ="Intervention [" + idIncident + "] à " + lieu + "prévu le " + datePlanifiee;
		this.interventionsAssignees.add(intervention);
		return intervention;
	}
	public void mettreAJourStatut (String idDossier , String nouveauStatut ) {
		System.out.println("Agent"+ getNom()+" :dossier " + idDossier +" mis à jour  -> " + nouveauStatut);;
	}
	
	
}
