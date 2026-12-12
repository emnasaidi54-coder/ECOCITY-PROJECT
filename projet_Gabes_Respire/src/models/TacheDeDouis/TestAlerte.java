package models.TacheDeDouis;

public class TestAlerte {
    public static void main(String[] args) {
        Alerte a = new Alerte("AL1", "Fumée dense", "Fumée signalée près de la zone industrielle", "Gabès Sud");
        System.out.println(a);                          // [En_Attente] Fumée dense (Gabès Sud)

        try {
            a.diffuserAlerte();                         // doit échouer : pas encore validée
        } catch (IllegalStateException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }

        a.valider();
        a.diffuserAlerte();                             // doit réussir
        System.out.println(a);                          // [Validee] Fumée dense (Gabès Sud)
    }
}