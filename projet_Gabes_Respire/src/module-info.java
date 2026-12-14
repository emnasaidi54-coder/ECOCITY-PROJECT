module projet_Gabes_Respire {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    opens controllers to javafx.fxml;
    opens views to javafx.fxml, javafx.graphics;
    opens models to javafx.base, javafx.fxml, javafx.graphics;

    exports projet_Gabes_Respire;
    exports controllers;
    exports views;
    exports models;
}