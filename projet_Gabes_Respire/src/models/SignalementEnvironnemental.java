package models;

import java.time.LocalDateTime;

public abstract class SignalementEnvironnemental extends Signalement {

    public SignalementEnvironnemental(String idCitoyen, String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation) {
        super(idCitoyen, idSignalement, description, localisation, dateSignalement, dateObservation);
    }

    public SignalementEnvironnemental() {
        super();
    }


}
