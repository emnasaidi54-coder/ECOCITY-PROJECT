package models;

import java.time.LocalDateTime;

public class SignalementAir extends SignalementEnvironnemental{
    private String typeObservation;//type comme fummee,odeur indisirable....

    public SignalementAir(String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation, String typeObservation) {
        super(idSignalement, description, localisation, dateSignalement, dateObservation);
        this.typeObservation = typeObservation;
    }
}
