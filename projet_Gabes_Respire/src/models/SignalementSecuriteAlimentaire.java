package models;

import java.time.LocalDateTime;


public class SignalementSecuriteAlimentaire extends Signalement {
    private String produitConcerne ;

    public SignalementSecuriteAlimentaire(String idCitoyen, String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation, String produitConcerne) {
        super(idCitoyen, idSignalement, description, localisation, dateSignalement, dateObservation);
        this.produitConcerne = produitConcerne;
    }

    @Override
    public String getCategorie() {
        return "Sécurité alimentaire";
    }

    public SignalementSecuriteAlimentaire() {
        super();
        System.out.println("Produit concerné :");
        this.produitConcerne = sc.nextLine();
    }

    public String getProduitConcerne() {
        return produitConcerne;
    }

    @Override
    public String toString() {
        return "SignalementSecuriteAlimentaire{" +
                "produitConcerne='" + produitConcerne + '\'' +
                "} " + super.toString();
    }
}
