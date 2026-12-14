package models;

import java.time.LocalDateTime;

public class SignalementMarin extends SignalementEnvironnemental{
    private String zoneLittorale;//emplacement exact de la zone affectée

    public SignalementMarin(String idCitoyen, String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation, String zoneLittorale) {
        super(idCitoyen, idSignalement, description, localisation, dateSignalement, dateObservation);
        this.zoneLittorale = zoneLittorale;
    }

    @Override
    public String getCategorie() {
        return "Pollution marine";
    }

    public SignalementMarin() {
        super();
        System.out.println("Zone littorale :");
        this.zoneLittorale = sc.nextLine();
    }

    public String getZoneLittorale() {
        return zoneLittorale;
    }

    @Override
    public String toString() {
        return "SignalementMarin{" +
                "zoneLittorale='" + zoneLittorale + '\'' +
                "} " + super.toString();
    }
}
