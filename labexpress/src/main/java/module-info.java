module org.example.labexpress {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens org.example.labexpress to javafx.fxml;
    opens org.example.labexpress.controller to javafx.fxml;
    opens org.example.labexpress.model to javafx.base;

    exports org.example.labexpress;
    exports org.example.labexpress.controller;
    exports org.example.labexpress.model;
    exports org.example.labexpress.repository;
    exports org.example.labexpress.dao;
}