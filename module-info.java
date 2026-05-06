module com.example.vehicles {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens com.example.vehicless to javafx.fxml;
    opens com.example.vehicless.controller to javafx.fxml;
    opens com.example.vehicless.model to javafx.base;

    exports com.example.vehicless;
    exports com.example.vehicless.controller;
    exports com.example.vehicless.model;
}