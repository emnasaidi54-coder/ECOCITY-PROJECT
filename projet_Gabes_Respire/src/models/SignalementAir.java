package models;

import java.time.LocalDateTime;
import java.util.Scanner;

public class SignalementAir extends SignalementEnvironnemental{
    private String typeObservation;//type comme fummee,odeur indisirable....

    public SignalementAir(String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation, String typeObservation) {
        super(idSignalement, description, localisation, dateSignalement, dateObservation);
        this.typeObservation = typeObservation;
    }
    Scanner sc=new Scanner(System.in);
    public SignalementAir() {
        super();
        System.out.println("Type d'observation (fumée, odeur...) :");
        this.typeObservation = sc.nextLine();
    }

    public String getTypeObservation() {
        return typeObservation;
    }

    @Override
    public String toString() {
        return "SignalementAir{" +
                "typeObservation='" + typeObservation + '\'' +
                "} " + super.toString();
    }

}
