package org.example.labexpress.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.labexpress.model.Paciente;
import org.example.labexpress.repository.LabExpressRepository;

public class PacienteController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDireccion;
    @FXML private ComboBox<String> cbPrevision;

    @FXML private TableView<Paciente> tablaPacientes;
    @FXML private TableColumn<Paciente, String> colRut;
    @FXML private TableColumn<Paciente, String> colNombre;
    @FXML private TableColumn<Paciente, String> colTelefono;
    @FXML private TableColumn<Paciente, String> colDireccion;
    @FXML private TableColumn<Paciente, String> colPrevision;

    private final LabExpressRepository repository = new LabExpressRepository();
    private final ObservableList<Paciente> listaPacientes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbPrevision.setItems(FXCollections.observableArrayList("Fonasa", "Isapre", "Particular"));
        cbPrevision.getSelectionModel().selectFirst();

        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRut()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefono()));
        colDireccion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDireccion()));
        colPrevision.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPrevisionSalud()));

        tablaPacientes.setItems(listaPacientes);
        tablaPacientes.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                txtRut.setText(sel.getRut());
                txtRut.setDisable(true);
                txtNombre.setText(sel.getNombre());
                txtTelefono.setText(sel.getTelefono());
                txtDireccion.setText(sel.getDireccion());
                cbPrevision.setValue(sel.getPrevisionSalud());
            }
        });

        cargarTabla();
    }

    @FXML
    public void registrarPaciente() {
        try {
            Paciente p = new Paciente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtDireccion.getText(),
                    cbPrevision.getValue()
            );
            repository.registrarPaciente(p);
            cargarTabla();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Paciente registrado correctamente.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Validación", e.getMessage());
        }
    }

    @FXML
    public void actualizarPaciente() {
        try {
            Paciente p = new Paciente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtDireccion.getText(),
                    cbPrevision.getValue()
            );
            repository.actualizarPaciente(p);
            cargarTabla();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Datos del paciente actualizados.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void eliminarPaciente() {
        Paciente sel = tablaPacientes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un paciente en la tabla.");
            return;
        }
        try {
            repository.eliminarPaciente(sel.getRut());
            cargarTabla();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "Paciente eliminado correctamente.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void limpiarFormulario() {
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        txtDireccion.clear();
        cbPrevision.getSelectionModel().selectFirst();
        tablaPacientes.getSelectionModel().clearSelection();
    }

    private void cargarTabla() {
        try {
            listaPacientes.setAll(repository.listarPacientes());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}