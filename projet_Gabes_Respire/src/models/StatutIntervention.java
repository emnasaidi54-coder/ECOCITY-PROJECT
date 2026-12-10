package models;

public enum StatutIntervention {
    PLANIFIEE("Planifiée"),
    EN_COURS("En cours"),
    TERMINEE("Terminée");
    private final String libelle;
    StatutIntervention(String libelle) {

        this.libelle = libelle;
    }
    public String getLibelle() {
        return libelle;
    }
}
