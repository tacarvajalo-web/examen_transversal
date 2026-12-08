package org.example.labexpress.dao;

import org.example.labexpress.model.ExamenDomiciliario;
import java.util.List;

public interface ExamenDAO {
    List<ExamenDomiciliario> obtenerTodos() throws PersistenciaException;
    void insertar(ExamenDomiciliario examenDomiciliario) throws PersistenciaException;
    void actualizar(ExamenDomiciliario examenDomiciliario) throws PersistenciaException;
    void eliminar(String codigoOrden) throws PersistenciaException;
}