module projet_Gabes_Respire {
    requires javafx.controls;
    requires javafx.fxml;

    opens controllers to javafx.fxml;
    opens views to javafx.fxml , javafx.graphics;
    opens models to javafx.base;

    exports projet_Gabes_Respire;
    exports controllers;
    exports views;
    exports models;
}