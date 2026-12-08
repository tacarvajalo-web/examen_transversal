package org.example.labexpress.repository;

import org.example.labexpress.dao.*;
import org.example.labexpress.model.*;
import java.util.List;

public class LabExpressRepository {
    private static final int MAX_EXAMENES_POR_PACIENTE = 5;
    private static final int MAX_ACTIVOS_SANGRE = 20;
    private static final int MAX_ACTIVOS_IMAGENOLOGIA = 10;
    private static final int MAX_ACTIVOS_MICROBIOLOGICO = 12;

    private final PacienteDAO pacienteDAO;
    private final ExamenDAO examenDAO;

    public LabExpressRepository() {
        this.pacienteDAO = new PacienteDAOImpl();
        this.examenDAO = new ExamenDAOImpl();
    }

    // --- OPERACIONES DE PACIENTES ---
    public List<Paciente> listarPacientes() {
        return pacienteDAO.obtenerTodos();
    }

    public void registrarPaciente(Paciente p) {
        if (pacienteDAO.buscarPorRut(p.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un paciente registrado con el RUT " + p.getRut());
        }
        pacienteDAO.insertar(p);
    }

    public void actualizarPaciente(Paciente p) {
        if (pacienteDAO.buscarPorRut(p.getRut()) == null) {
            throw new IllegalArgumentException("No existe un paciente con RUT " + p.getRut());
        }
        pacienteDAO.actualizar(p);
    }

    public void eliminarPaciente(String rut) {
        pacienteDAO.eliminar(rut);
    }

    // --- OPERACIONES DE EXÁMENES (Con sobrecarga IL 1.2) ---
    public List<ExamenDomiciliario> listarExamenes() {
        return examenDAO.obtenerTodos();
    }

    public List<ExamenDomiciliario> listarExamenes(String rutPaciente) {
        if (rutPaciente == null || rutPaciente.isBlank() || "Todos".equalsIgnoreCase(rutPaciente)) {
            return examenDAO.obtenerTodos();
        }
        return examenDAO.obtenerTodos().stream()
                .filter(e -> e.getRutPaciente().equalsIgnoreCase(rutPaciente.trim()))
                .toList();
    }

    public void registrarExamen(ExamenDomiciliario nuevo) {
        if (pacienteDAO.buscarPorRut(nuevo.getRutPaciente()) == null) {
            throw new IllegalArgumentException("El paciente con RUT " + nuevo.getRutPaciente() + " no está registrado.");
        }

        List<ExamenDomiciliario> existentes = examenDAO.obtenerTodos();

        // C5: Código único
        boolean duplicado = existentes.stream()
                .anyMatch(e -> e.getCodigo().equalsIgnoreCase(nuevo.getCodigo()));
        if (duplicado) {
            throw new IllegalArgumentException("El código de orden " + nuevo.getCodigo() + " ya existe.");
        }

        // R2: Máximo 5 exámenes por paciente
        long cantidadPorPaciente = existentes.stream()
                .filter(e -> e.getRutPaciente().equalsIgnoreCase(nuevo.getRutPaciente()))
                .count();
        if (cantidadPorPaciente >= MAX_EXAMENES_POR_PACIENTE) {
            throw new IllegalStateException("Regla R2: El paciente ya alcanzó el máximo de " + MAX_EXAMENES_POR_PACIENTE + " exámenes.");
        }

        // R3: Capacidad máxima activa por tipo (excluyendo "Resultado emitido")
        validarCapacidadActiva(existentes, nuevo);

        nuevo.setArancelTotal(nuevo.calculoArancelTotal());
        examenDAO.insertar(nuevo);
    }

    public void actualizarExamen(ExamenDomiciliario editado) {
        List<ExamenDomiciliario> existentes = examenDAO.obtenerTodos();
        // Verificar capacidad activa si se reactivó un examen que estaba emitido
        List<ExamenDomiciliario> sinElActual = existentes.stream()
                .filter(e -> !e.getCodigo().equalsIgnoreCase(editado.getCodigo()))
                .toList();
        validarCapacidadActiva(sinElActual, editado);

        editado.setArancelTotal(editado.calculoArancelTotal());
        examenDAO.actualizar(editado);
    }

    public void avanzarEstadoExamen(ExamenDomiciliario examen) {
        examen.avanzarEstado();
        examenDAO.actualizar(examen);
    }

    public void eliminarExamen(String codigo) {
        examenDAO.eliminar(codigo);
    }

    private void validarCapacidadActiva(List<ExamenDomiciliario> lista, ExamenDomiciliario examen) {
        if ("Resultado emitido".equalsIgnoreCase(examen.getEstado())) {
            return;
        }
        long activosMismoTipo = lista.stream()
                .filter(e -> !"Resultado emitido".equalsIgnoreCase(e.getEstado()))
                .filter(e -> e.getClass().equals(examen.getClass()))
                .count();

        if (examen instanceof ExamenSangre && activosMismoTipo >= MAX_ACTIVOS_SANGRE) {
            throw new IllegalStateException("Regla R3: Se alcanzó el máximo de 20 exámenes de sangre activos.");
        } else if (examen instanceof ExamenImagenologia && activosMismoTipo >= MAX_ACTIVOS_IMAGENOLOGIA) {
            throw new IllegalStateException("Regla R3: Se alcanzó el máximo de 10 exámenes de imagenología activos.");
        } else if (examen instanceof ExamenMicrobiologico && activosMismoTipo >= MAX_ACTIVOS_MICROBIOLOGICO) {
            throw new IllegalStateException("Regla R3: Se alcanzó el máximo de 12 exámenes microbiológicos activos.");
        }
    }
}