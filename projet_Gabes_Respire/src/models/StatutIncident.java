package models;

public enum StatutIncident {
    EN_ATTENTE("En attente de vérification"),
    EN_COURS("En cours de traitement"),
    RESOLU("Résolu");
    private final String libelle;  // le texte associé à chaque valeur,c'est plus lisible pour l'utilisateur

    StatutIncident(String libelle) { // constructeur de l'enum
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }


}
