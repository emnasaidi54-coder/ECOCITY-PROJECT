package models.TacheDeRanim;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Prelevement implements java.io.Serializable
{
    private final String idPrelevement;
    private String typeEchantillon;
    private final LocalDateTime datePrelevement;
    private String lieuPrelevement;
    private String description;
    private final List<AnalyseLaboratoire> analyses = new ArrayList<>();


    public Prelevement(String idPrelevement, String typeEchantillon, LocalDateTime datePrelevement, String lieuPrelevement, String description)
    {
        this.idPrelevement = AnalyseLaboratoire.exigerTexte(idPrelevement, "idPrelevement");
        this.typeEchantillon = AnalyseLaboratoire.exigerTexte(typeEchantillon, "typeEchantillon");
        if (datePrelevement == null) throw new IllegalArgumentException("datePrelevement obligatoire");
        this.datePrelevement = datePrelevement;
        this.lieuPrelevement = AnalyseLaboratoire.exigerTexte(lieuPrelevement, "lieuPrelevement");
        this.description = description == null ? "" : description.trim();
    }

    public void enregistrerPrelevement() {}
    public boolean associerAnalyse(AnalyseLaboratoire analyse)
    {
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
    public List<AnalyseLaboratoire> getAnalyses()
    {
        return Collections.unmodifiableList(analyses);
    }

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
    public String toString()
    {
        String desc = description.isBlank() ? "(aucune)" : description;
        return idPrelevement + " - " + typeEchantillon + "\n"
                + "Lieu : " + lieuPrelevement + "\n"
                + "Description : " + desc + "\n"
                + "Date : " + datePrelevement.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                + "  |  " + analyses.size() + " analyse(s)";
    }
}












