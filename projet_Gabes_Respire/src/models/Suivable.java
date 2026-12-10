package models;
//Implémentée par Signalement et Incident : elle impose la consultation de l'état et la tenue d'un historique
public interface Suivable {
    String consulterEtat();
    void ajouterHistorique(String entree);
}
