package models.TacheDeRanim;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Prelevement
{
    private final String idPrelevement;
    private String typeEchantillon;
    private final LocalDateTime datePrelevement;
   // localisation est une classe définit par le membre 3
    private Localisation lieuPrelevement;
    private String description;
    private final List<AnalyseLaboratoire> analyses = new ArrayList<>();


    static String exigerTexte(String valeur, String champ) {
        if (valeur == null || valeur.trim().isEmpty()) {
            System.out.println(champ + " obligatoire");
            return null;   // null = valeur refusée
        }
        return valeur.trim();
    }

    private Prelevement(String idPrelevement, String typeEchantillon,
                        LocalDateTime datePrelevement, Localisation lieuPrelevement,
                        String description) {
        this.idPrelevement = idPrelevement.trim();
        this.typeEchantillon = typeEchantillon.trim();
        this.datePrelevement = datePrelevement;
        this.lieuPrelevement = lieuPrelevement;
        this.description = description == null ? "" : description.trim();
    }











}
