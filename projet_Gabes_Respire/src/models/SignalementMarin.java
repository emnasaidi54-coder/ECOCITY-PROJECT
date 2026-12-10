package models;

import java.time.LocalDateTime;

public class SignalementMarin extends SignalementEnvironnemental{
    private String zoneLittorale;//emplacement exacte du zone affecte

    public SignalementMarin(String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation, String zoneLittorale) {
        super(idSignalement, description, localisation, dateSignalement, dateObservation);
        this.zoneLittorale = zoneLittorale;
    }
}
