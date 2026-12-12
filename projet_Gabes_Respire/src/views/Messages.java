package views;

import javafx.scene.control.Alert;

//affiche une fenêtre quand une regle métier refuse une action, ou pour informer
class Messages
{

    //si un controleur ou un modele signale une erreur on affiche son message
    static void executer(Runnable action)
    {
        try
        {
            action.run();
        } catch (RuntimeException e)
        {
            erreur(e.getMessage());
        }
    }

    static void erreur(String message)
    {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    static void info(String message)
    {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }
}
