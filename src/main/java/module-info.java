module com.duoc.cafeteria {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires java.sql;

    opens com.duoc.cafeteria to javafx.fxml;
    exports com.duoc.cafeteria;
    exports com.duoc.cafeteria.controller;
    opens com.duoc.cafeteria.controller to javafx.fxml;

    opens com.duoc.cafeteria.model to javafx.base;
}
