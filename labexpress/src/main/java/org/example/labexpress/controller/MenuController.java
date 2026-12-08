package org.example.labexpress.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import java.io.IOException;

public class MenuController {

    @FXML
    private BorderPane contenedorPrincipal;

    @FXML
    public void initialize() {
        mostrarVistaPacientes();
    }

    @FXML
    public void mostrarVistaPacientes() {
        cargarVista("/org/example/labexpress/view/PacientesView.fxml");
    }

    @FXML
    public void mostrarVistaExamenes() {
        cargarVista("/org/example/labexpress/view/ExamenesView.fxml");
    }

    private void cargarVista(String rutaFxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent vista = loader.load();
            contenedorPrincipal.setCenter(vista);
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de Navegación");
            alert.setHeaderText(null);
            alert.setContentText("No se pudo cargar la vista: " + rutaFxml + "\n" + e.getMessage());
            alert.showAndWait();
        }
    }
}