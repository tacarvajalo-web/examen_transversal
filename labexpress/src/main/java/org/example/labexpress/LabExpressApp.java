package org.example.labexpress;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LabExpressApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/labexpress/view/MenuPrincipal.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 700);
        stage.setTitle("LabExpress - Sistema de Exámenes Domiciliarios");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}