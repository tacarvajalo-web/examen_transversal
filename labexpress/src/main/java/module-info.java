module org.example.labexpress {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.labexpress to javafx.fxml;
    exports org.example.labexpress;
}