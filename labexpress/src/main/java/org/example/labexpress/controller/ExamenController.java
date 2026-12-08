package org.example.labexpress.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import org.example.labexpress.model.*;
import org.example.labexpress.repository.LabExpressRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExamenController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbRutPaciente;
    @FXML private ComboBox<String> cbTipoExamen;
    @FXML private ComboBox<String> cbPadecimiento;
    @FXML private ComboBox<String> cbUrgencia;
    @FXML private TextField txtDistancia;

    @FXML private HBox panelSangre;
    @FXML private TextField txtTubos;
    @FXML private CheckBox chkAyuno;

    @FXML private HBox panelImagenologia;
    @FXML private ComboBox<String> cbZonaAnatomica;
    @FXML private CheckBox chkContraste;

    @FXML private HBox panelMicrobiologico;
    @FXML private ComboBox<String> cbTipoMuestra;
    @FXML private TextField txtHorasIncubacion;

    @FXML private ComboBox<String> cbFiltroPaciente;

    @FXML private TableView<ExamenDomiciliario> tablaExamenes;
    @FXML private TableColumn<ExamenDomiciliario, String> colCodigo;
    @FXML private TableColumn<ExamenDomiciliario, String> colRut;
    @FXML private TableColumn<ExamenDomiciliario, String> colTipo;
    @FXML private TableColumn<ExamenDomiciliario, String> colPadecimiento;
    @FXML private TableColumn<ExamenDomiciliario, String> colUrgencia;
    @FXML private TableColumn<ExamenDomiciliario, Double> colDistancia;
    @FXML private TableColumn<ExamenDomiciliario, String> colEstado;
    @FXML private TableColumn<ExamenDomiciliario, Integer> colArancel;

    private final LabExpressRepository repository = new LabExpressRepository();
    private final ObservableList<ExamenDomiciliario> listaExamenes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbTipoExamen.setItems(FXCollections.observableArrayList("Sangre", "Imagenología", "Microbiológico"));
        cbTipoExamen.getSelectionModel().selectFirst();

        cbPadecimiento.setItems(FXCollections.observableArrayList("Ninguno", "Crónico", "Agudo", "Infeccioso"));
        cbPadecimiento.getSelectionModel().selectFirst();

        cbUrgencia.setItems(FXCollections.observableArrayList("Normal", "Urgente"));
        cbUrgencia.getSelectionModel().selectFirst();

        cbZonaAnatomica.setItems(FXCollections.observableArrayList("Abdominal", "Torácica", "Articular", "Cardiovascular"));
        cbZonaAnatomica.getSelectionModel().selectFirst();

        cbTipoMuestra.setItems(FXCollections.observableArrayList("Hisopado", "Orina", "Secreción", "Tejido"));
        cbTipoMuestra.getSelectionModel().selectFirst();

        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRutPaciente()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(obtenerNombreTipo(d.getValue())));
        colPadecimiento.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPadecimiento()));
        colUrgencia.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUrgencia()));
        colDistancia.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getDistanciaTraslado()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colArancel.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getArancelTotal()));

        tablaExamenes.setItems(listaExamenes);
        tablaExamenes.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                cargarExamenEnFormulario(sel);
            }
        });

        cargarDatosIniciales();
    }

    @FXML
    public void cambiarTipoExamen() {
        String tipo = cbTipoExamen.getValue();
        boolean esSangre = "Sangre".equals(tipo);
        boolean esImg = "Imagenología".equals(tipo);
        boolean esMicro = "Microbiológico".equals(tipo);

        panelSangre.setVisible(esSangre);
        panelSangre.setManaged(esSangre);

        panelImagenologia.setVisible(esImg);
        panelImagenologia.setManaged(esImg);

        panelMicrobiologico.setVisible(esMicro);
        panelMicrobiologico.setManaged(esMicro);
    }

    @FXML
    public void registrarExamen() {
        try {
            ExamenDomiciliario examen = construirExamenDesdeFormulario("Agendado", LocalDate.now().toString());
            repository.registrarExamen(examen);
            cargarTabla();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Examen Registrado",
                    "Orden " + examen.getCodigo() + " guardada.\nArancel total: $" + examen.getArancelTotal());
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato Numérico", "Verifique distancia, tubos o horas de incubación.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Registrar", e.getMessage());
        }
    }

    @FXML
    public void actualizarExamen() {
        ExamenDomiciliario sel = tablaExamenes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un examen de la tabla para actualizar.");
            return;
        }
        try {
            ExamenDomiciliario editado = construirExamenDesdeFormulario(sel.getEstado(), sel.getFechaSolicitud());
            repository.actualizarExamen(editado);
            cargarTabla();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualizado",
                    "Examen actualizado. Nuevo arancel: $" + editado.getArancelTotal());
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato Numérico", "Verifique los valores numéricos ingresados.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Actualizar", e.getMessage());
        }
    }

    @FXML
    public void avanzarEstado() {
        ExamenDomiciliario sel = tablaExamenes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un examen en la tabla.");
            return;
        }
        try {
            repository.avanzarEstadoExamen(sel);
            cargarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado",
                    "El examen " + sel.getCodigo() + " pasó a: " + sel.getEstado());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Estado", e.getMessage());
        }
    }

    @FXML
    public void verProtocoloClinico() {
        ExamenDomiciliario sel = tablaExamenes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un examen en la tabla.");
            return;
        }
        String detalle = "Orden: " + sel.getCodigo() + " (" + obtenerNombreTipo(sel) + ")\n\n"
                + "Indicaciones de preparación:\n" + sel.obtenerIndicaciones() + "\n\n"
                + "Tiempo estimado de entrega: " + sel.calculoTiempoEntrega() + " horas.";
        mostrarAlerta(Alert.AlertType.INFORMATION, "Protocolo Clínico", detalle);
    }

    @FXML
    public void eliminarExamen() {
        ExamenDomiciliario sel = tablaExamenes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un examen para eliminar.");
            return;
        }
        try {
            repository.eliminarExamen(sel.getCodigo());
            cargarTabla();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "Examen " + sel.getCodigo() + " eliminado.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void filtrarPorPaciente() {
        try {
            String filtro = cbFiltroPaciente.getValue();
            listaExamenes.setAll(repository.listarExamenes(filtro));
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void limpiarFormulario() {
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        cbRutPaciente.setDisable(false);
        cbTipoExamen.setDisable(false);
        cbTipoExamen.getSelectionModel().selectFirst();
        cambiarTipoExamen();
        cbPadecimiento.getSelectionModel().selectFirst();
        cbUrgencia.getSelectionModel().selectFirst();
        txtDistancia.setText("5.0");
        txtTubos.setText("2");
        chkAyuno.setSelected(false);
        chkContraste.setSelected(false);
        txtHorasIncubacion.setText("24");
        tablaExamenes.getSelectionModel().clearSelection();
    }

    private ExamenDomiciliario construirExamenDesdeFormulario(String estado, String fecha) {
        String codigo = txtCodigo.getText();
        String rut = cbRutPaciente.getValue();
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un paciente registrado.");
        }
        String padecimiento = cbPadecimiento.getValue();
        String urgencia = cbUrgencia.getValue();
        double distancia = Double.parseDouble(txtDistancia.getText().trim());

        return switch (cbTipoExamen.getValue()) {
            case "Sangre" -> new ExamenSangre(codigo, rut, padecimiento, urgencia, distancia, fecha, 0, estado,
                    Integer.parseInt(txtTubos.getText().trim()), chkAyuno.isSelected());
            case "Imagenología" -> new ExamenImagenologia(codigo, rut, padecimiento, urgencia, distancia, fecha, 0, estado,
                    cbZonaAnatomica.getValue(), chkContraste.isSelected());
            default -> new ExamenMicrobiologico(codigo, rut, padecimiento, urgencia, distancia, fecha, 0, estado,
                    cbTipoMuestra.getValue(), Integer.parseInt(txtHorasIncubacion.getText().trim()));
        };
    }

    private void cargarExamenEnFormulario(ExamenDomiciliario sel) {
        txtCodigo.setText(sel.getCodigo());
        txtCodigo.setDisable(true); // C5: código no editable tras el registro
        cbRutPaciente.setValue(sel.getRutPaciente());
        cbRutPaciente.setDisable(true);
        cbPadecimiento.setValue(sel.getPadecimiento());
        cbUrgencia.setValue(sel.getUrgencia());
        txtDistancia.setText(String.valueOf(sel.getDistanciaTraslado()));

        cbTipoExamen.setDisable(true);
        if (sel instanceof ExamenSangre s) {
            cbTipoExamen.setValue("Sangre");
            cambiarTipoExamen();
            txtTubos.setText(String.valueOf(s.getCantidadTubos()));
            chkAyuno.setSelected(s.isRequiereAyuno());
        } else if (sel instanceof ExamenImagenologia i) {
            cbTipoExamen.setValue("Imagenología");
            cambiarTipoExamen();
            cbZonaAnatomica.setValue(i.getZonaAnatomica());
            chkContraste.setSelected(i.isRequiereContraste());
        } else if (sel instanceof ExamenMicrobiologico m) {
            cbTipoExamen.setValue("Microbiológico");
            cambiarTipoExamen();
            cbTipoMuestra.setValue(m.getTipoMuestra());
            txtHorasIncubacion.setText(String.valueOf(m.getHorasIncubacion()));
        }
    }

    private void cargarDatosIniciales() {
        try {
            List<String> ruts = repository.listarPacientes().stream().map(Paciente::getRut).toList();
            cbRutPaciente.setItems(FXCollections.observableArrayList(ruts));
            if (!ruts.isEmpty()) {
                cbRutPaciente.getSelectionModel().selectFirst();
            }

            List<String> opcionesFiltro = new ArrayList<>();
            opcionesFiltro.add("Todos");
            opcionesFiltro.addAll(ruts);
            cbFiltroPaciente.setItems(FXCollections.observableArrayList(opcionesFiltro));
            cbFiltroPaciente.getSelectionModel().selectFirst();

            cargarTabla();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión", e.getMessage());
        }
    }

    private void cargarTabla() {
        listaExamenes.setAll(repository.listarExamenes(cbFiltroPaciente.getValue()));
    }

    private String obtenerNombreTipo(ExamenDomiciliario e) {
        if (e instanceof ExamenSangre) return "Examen de Sangre";
        if (e instanceof ExamenImagenologia) return "Imagenología";
        if (e instanceof ExamenMicrobiologico) return "Microbiológico";
        return "Examen";
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}