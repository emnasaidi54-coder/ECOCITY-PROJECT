package models;

import java.time.LocalDateTime;
import java.util.Scanner;

public class SignalementMarin extends SignalementEnvironnemental{
    private String zoneLittorale;//emplacement exacte du zone affecte

    public SignalementMarin(String idSignalement, String description, String localisation, LocalDateTime dateSignalement, LocalDateTime dateObservation, String zoneLittorale) {
        super(idSignalement, description, localisation, dateSignalement, dateObservation);
        this.zoneLittorale = zoneLittorale;
    }
    Scanner sc= new Scanner(System.in);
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
