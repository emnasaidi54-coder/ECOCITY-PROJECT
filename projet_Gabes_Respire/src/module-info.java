module projet_Gabes_Respire {
    requires javafx.controls;
    requires javafx.fxml;

    opens controllers to javafx.fxml;
    opens views to javafx.fxml;

    exports controllers;
    exports views;
    exports models;
}

