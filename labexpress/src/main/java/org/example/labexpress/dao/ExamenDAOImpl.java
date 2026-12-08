package org.example.labexpress.dao;

import org.example.labexpress.conexion.ConexionBD;
import org.example.labexpress.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExamenDAOImpl implements ExamenDAO {
    private static final int TIPO_SANGRE = 1;
    private static final int TIPO_MICROBIOLOGICO = 2;
    private static final int TIPO_IMAGENOLOGIA = 3;

    @Override
    public List<ExamenDomiciliario> obtenerTodos() throws PersistenciaException {
        String sql = """
            SELECT codigo_orden, rut_paciente, id_tipo, padecimiento, urgencia,
                   estado, distancia_km, fecha_solicitud, arancel_total,
                   cantidad_tubos, requiere_ayuno,
                   zona_anatomica, requiere_contraste,
                   tipo_muestra, horas_incubacion
            FROM examen_domiciliario
            ORDER BY codigo_orden
        """;
        List<ExamenDomiciliario> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigo = rs.getString("codigo_orden");
                String rutPaciente = rs.getString("rut_paciente");
                int idTipo = rs.getInt("id_tipo");
                String padecimiento = rs.getString("padecimiento");
                String urgencia = rs.getString("urgencia");
                String estado = rs.getString("estado");
                double distanciaTraslado = rs.getDouble("distancia_km");
                String fechaSolicitud = rs.getString("fecha_solicitud");
                int arancelTotal = rs.getInt("arancel_total");

                ExamenDomiciliario examen;
                if (idTipo == TIPO_SANGRE) {
                    examen = new ExamenSangre(codigo, rutPaciente, padecimiento, urgencia,
                            distanciaTraslado, fechaSolicitud, arancelTotal, estado,
                            rs.getInt("cantidad_tubos"), rs.getBoolean("requiere_ayuno"));
                } else if (idTipo == TIPO_MICROBIOLOGICO) {
                    examen = new ExamenMicrobiologico(codigo, rutPaciente, padecimiento, urgencia,
                            distanciaTraslado, fechaSolicitud, arancelTotal, estado,
                            rs.getString("tipo_muestra"), rs.getInt("horas_incubacion"));
                } else {
                    examen = new ExamenImagenologia(codigo, rutPaciente, padecimiento, urgencia,
                            distanciaTraslado, fechaSolicitud, arancelTotal, estado,
                            rs.getString("zona_anatomica"), rs.getBoolean("requiere_contraste"));
                }
                lista.add(examen);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los exámenes desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(ExamenDomiciliario examen) throws PersistenciaException {
        String sql = """
            INSERT INTO examen_domiciliario (
                codigo_orden, rut_paciente, id_tipo, padecimiento, urgencia,
                estado, distancia_km, fecha_solicitud, arancel_total,
                cantidad_tubos, requiere_ayuno,
                zona_anatomica, requiere_contraste,
                tipo_muestra, horas_incubacion
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, examen.getCodigo());
            ps.setString(2, examen.getRutPaciente());
            ps.setString(4, examen.getPadecimiento());
            ps.setString(5, examen.getUrgencia());
            ps.setString(6, examen.getEstado());
            ps.setDouble(7, examen.getDistanciaTraslado());
            ps.setString(8, examen.getFechaSolicitud());
            ps.setInt(9, examen.calculoArancelTotal());

            asignarParametrosEspecificos(ps, examen, 3, 10);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el examen " + examen.getCodigo(), e);
        }
    }

    @Override
    public void actualizar(ExamenDomiciliario examen) throws PersistenciaException {
        String sql = """
            UPDATE examen_domiciliario SET
                padecimiento = ?, urgencia = ?, estado = ?, distancia_km = ?, arancel_total = ?,
                cantidad_tubos = ?, requiere_ayuno = ?,
                zona_anatomica = ?, requiere_contraste = ?,
                tipo_muestra = ?, horas_incubacion = ?
            WHERE codigo_orden = ?
        """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, examen.getPadecimiento());
            ps.setString(2, examen.getUrgencia());
            ps.setString(3, examen.getEstado());
            ps.setDouble(4, examen.getDistanciaTraslado());
            ps.setInt(5, examen.calculoArancelTotal());

            asignarParametrosEspecificos(ps, examen, -1, 6);
            ps.setString(12, examen.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el examen " + examen.getCodigo(), e);
        }
    }

    @Override
    public void eliminar(String codigoOrden) throws PersistenciaException {
        String sql = "DELETE FROM examen_domiciliario WHERE codigo_orden = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoOrden);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el examen " + codigoOrden, e);
        }
    }

    private void asignarParametrosEspecificos(PreparedStatement ps, ExamenDomiciliario examen, int idxTipo, int idxInicio) throws SQLException {
        if (examen instanceof ExamenSangre s) {
            if (idxTipo > 0) ps.setInt(idxTipo, TIPO_SANGRE);
            ps.setInt(idxInicio, s.getCantidadTubos());
            ps.setBoolean(idxInicio + 1, s.isRequiereAyuno());
            ps.setNull(idxInicio + 2, Types.VARCHAR);
            ps.setNull(idxInicio + 3, Types.BOOLEAN);
            ps.setNull(idxInicio + 4, Types.VARCHAR);
            ps.setNull(idxInicio + 5, Types.INTEGER);
        } else if (examen instanceof ExamenMicrobiologico m) {
            if (idxTipo > 0) ps.setInt(idxTipo, TIPO_MICROBIOLOGICO);
            ps.setNull(idxInicio, Types.INTEGER);
            ps.setNull(idxInicio + 1, Types.BOOLEAN);
            ps.setNull(idxInicio + 2, Types.VARCHAR);
            ps.setNull(idxInicio + 3, Types.BOOLEAN);
            ps.setString(idxInicio + 4, m.getTipoMuestra());
            ps.setInt(idxInicio + 5, m.getHorasIncubacion());
        } else if (examen instanceof ExamenImagenologia i) {
            if (idxTipo > 0) ps.setInt(idxTipo, TIPO_IMAGENOLOGIA);
            ps.setNull(idxInicio, Types.INTEGER);
            ps.setNull(idxInicio + 1, Types.BOOLEAN);
            ps.setString(idxInicio + 2, i.getZonaAnatomica());
            ps.setBoolean(idxInicio + 3, i.isRequiereContraste());
            ps.setNull(idxInicio + 4, Types.VARCHAR);
            ps.setNull(idxInicio + 5, Types.INTEGER);
        }
    }
}