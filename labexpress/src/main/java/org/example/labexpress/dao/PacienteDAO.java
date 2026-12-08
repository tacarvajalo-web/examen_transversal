package org.example.labexpress.dao;

import org.example.labexpress.model.Paciente;
import java.util.List;

public interface PacienteDAO {
    List<Paciente> obtenerTodos() throws PersistenciaException;
    Paciente buscarPorRut(String rut) throws PersistenciaException;
    void insertar(Paciente paciente) throws PersistenciaException;
    void actualizar(Paciente paciente) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
}