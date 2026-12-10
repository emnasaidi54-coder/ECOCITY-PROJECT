package models;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Prelevement
{
    private final String idPrelevement;
    private String typeEchantillon;
    private final LocalDateTime datePrelevement;
    //localisation est une classe définit par le membre 3
    private Localisation lieuPrelevement;
    private String description;


}
