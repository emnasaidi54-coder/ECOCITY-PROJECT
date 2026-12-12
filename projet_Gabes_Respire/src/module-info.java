module projet_Gabes_Respire {
    requires javafx.controls;
    requires javafx.fxml;

    exports projet_Gabes_Respire;
    opens views to javafx.graphics, javafx.fxml;
    opens controllers to javafx.fxml;
    opens models to javafx.base;
}