package models;

import java.time.LocalDateTime;
import java.util.Scanner;

public class SignalementSecuriteAlimentaire extends Signalement {
    private String produitConcerne ;

    public SignalementSecuriteAlimentaire(String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation, String produitConcerne) {
        super(idSignalement, description, localisation, dateSignalement, dateObservation);
        this.produitConcerne = produitConcerne;
    }
    Scanner sc=new Scanner(System.in);
    public SignalementSecuriteAlimentaire() {
        super();
        System.out.println("Produit concerné :");
        this.produitConcerne = sc.nextLine();
    }

    public String getProduitConcerne() {
        return produitConcerne;
    }
}
