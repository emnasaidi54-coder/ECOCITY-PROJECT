package models.TacheDeRanim;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Prelevement
{
    private final String idPrelevement;
    private String typeEchantillon;
    private final LocalDateTime datePrelevement;
    private String lieuPrelevement;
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
                        LocalDateTime datePrelevement, String lieuPrelevement,
                        String description) {
        this.idPrelevement = idPrelevement.trim();
        this.typeEchantillon = typeEchantillon.trim();
        this.datePrelevement = datePrelevement;
        this.lieuPrelevement = lieuPrelevement;
        this.description = description == null ? "" : description.trim();
    }

    public void enregistrerPrelevement() {}
    public boolean associerAnalyse(AnalyseLaboratoire analyse) {
        if (analyse == null) {
            System.out.println("analyse obligatoire");
            return false;
        }
        if (analyses.contains(analyse)) {
            System.out.println("Analyse déjà associée à ce prélèvement");
            return false;
        }
        analyses.add(analyse);
        return true;
    }
    public List<AnalyseLaboratoire> getAnalyses() { return Collections.unmodifiableList(analyses); }

    public String getIdPrelevement()
    {
        return idPrelevement;
    }
    public String getTypeEchantillon()
    {
        return typeEchantillon;
    }
    public LocalDateTime getDatePrelevement()
    {
        return datePrelevement;
    }
    public String getLieuPrelevement()
    {
        return lieuPrelevement;
    }
    public String getDescription()
    {
        return description;
    }

    @Override
    public String toString() {
        return "Prelevement[" + idPrelevement + ", " + typeEchantillon + ", " + lieuPrelevement
                + ", " + analyses.size() + " analyse(s)]";
    }
}











}
