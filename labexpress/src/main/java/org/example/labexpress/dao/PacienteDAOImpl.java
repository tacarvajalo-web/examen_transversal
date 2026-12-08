package org.example.labexpress.dao;

import org.example.labexpress.conexion.ConexionBD;
import org.example.labexpress.model.Paciente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAOImpl implements PacienteDAO {

    @Override
    public List<Paciente> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT rut, nombre, telefono, direccion, prevision_salud FROM paciente ORDER BY nombre";
        List<Paciente> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Paciente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("direccion"),
                        rs.getString("prevision_salud")
                ));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener pacientes.", e);
        }
    }

    @Override
    public Paciente buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre, telefono, direccion, prevision_salud FROM paciente WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Paciente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("direccion"),
                            rs.getString("prevision_salud")
                    );
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar paciente por RUT.", e);
        }
    }

    @Override
    public void insertar(Paciente p) throws PersistenciaException {
        String sql = "INSERT INTO paciente (rut, nombre, telefono, direccion, prevision_salud) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getPrevisionSalud());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar paciente (verifique si el RUT ya existe).", e);
        }
    }

    @Override
    public void actualizar(Paciente p) throws PersistenciaException {
        String sql = "UPDATE paciente SET nombre = ?, telefono = ?, direccion = ?, prevision_salud = ? WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTelefono());
            ps.setString(3, p.getDireccion());
            ps.setString(4, p.getPrevisionSalud());
            ps.setString(5, p.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar paciente.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM paciente WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar paciente.", e);
        }
    }
}