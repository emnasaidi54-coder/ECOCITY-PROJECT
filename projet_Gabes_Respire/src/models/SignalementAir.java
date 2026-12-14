package models;

import java.time.LocalDateTime;

public class SignalementAir extends SignalementEnvironnemental{
    private String typeObservation;//type comme fumée, odeur inhabituelle...

    public SignalementAir(String idCitoyen, String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation, String typeObservation) {
        super(idCitoyen, idSignalement, description, localisation, dateSignalement, dateObservation);
        this.typeObservation = typeObservation;
    }

    @Override
    public String getCategorie() {
        return "Pollution de l'air";
    }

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
