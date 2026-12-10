package models.TacheDeRanim;
import java.time.LocalDateTime;

public class Prelevement
{
    private final String idPrelevement;
    private String typeEchantillon;
    private final LocalDateTime datePrelevement;
   // localisation est une classe définit par le membre 3
    private Localisation lieuPrelevement;
    private String description;

    static String exigerTexte(String valeur, String nomChamp) {
        if (valeur == null || valeur.trim().isEmpty())
            throw new IllegalArgumentException(nomChamp + " obligatoire");
        return valeur.trim();
    }






}
