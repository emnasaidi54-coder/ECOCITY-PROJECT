package models;

import java.time.LocalDateTime;

public class SignalementSecuriteAlimentaire extends Signalement {
    private String produitConcerne ;

    public SignalementSecuriteAlimentaire(String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation, String produitConcerne) {
        super(idSignalement, description, localisation, dateSignalement, dateObservation);
        this.produitConcerne = produitConcerne;
    }

    public String getProduitConcerne() {
        return produitConcerne;
    }
}
