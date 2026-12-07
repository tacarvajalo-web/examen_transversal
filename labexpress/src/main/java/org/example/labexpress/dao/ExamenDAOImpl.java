package org.example.labexpress.dao;
import org.example.labexpress.conexion.ConexionBD;
import org.example.labexpress.model.ExamenDomiciliario;
import org.example.labexpress.model.ExamenSangre;
import org.example.labexpress.model.ExamenMicrobiologico;
import org.example.labexpress.model.ExamenImagenologia;
import org.example.labexpress.model.Paciente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ExamenDAOImpl implements ExamenDAO {
    private static final int TIPO_SANGRE = 1;
    private static final int TIPO_MICROBIOLOGICO = 2;
    private static final int TIPO_IMAGENOLOGIA= 3;

    public List<ExamenDomiciliario> obtenerTodos() throws PersistenciaException {
        String sql = """
            
                SELECT codigo_orden, rut_paciente, id_tipo, padecimiento, urgencia,
                   estado, distancia_km, fecha_solicitud, arancel_total,
                   cantidad_tubos, requiere_ayuno,
                   zona_anatomica, requiere_contraste,
                   tipo_muestra, horas_incubacion
                            FROM examen_domiciliario
                            ORDER BY
                codigo_orden
            """;
        List<ExamenDomiciliario> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()){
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
                    examen = new ExamenSangre(
                            codigo,
                            rutPaciente,
                            padecimiento,
                            urgencia,
                            distanciaTraslado,
                            fechaSolicitud,
                            arancelTotal,
                            estado,
                            rs.getInt("cantidad_tubos"),
                            rs.getBoolean("requiere_ayuno")
                    );
                } else if (idTipo == TIPO_MICROBIOLOGICO) {
                    examen = new ExamenMicrobiologico(
                            codigo,
                            rutPaciente,
                            padecimiento,
                            urgencia,
                            distanciaTraslado,
                            fechaSolicitud,
                            arancelTotal,
                            estado,
                            rs.getString("tipo_muestra"),
                            rs.getInt("horas_incubacion")
                    );
                } else {
                    examen = new ExamenImagenologia(
                            codigo,
                            rutPaciente,
                            padecimiento,
                            urgencia,
                            distanciaTraslado,
                            fechaSolicitud,
                            arancelTotal,
                            estado,
                            rs.getString("zona_anatomica"),
                            rs.getBoolean("requiere_contraste")
                    );
                }
                examen.setCodigo(codigo);
                lista.add(examen);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de exámenes desde la base de datos.", e);
        }
    }

    public void insertar(ExamenDomiciliario examenDomiciliario) throws PersistenciaException{}

    public void actualizar(ExamenDomiciliario examenDomiciliario) throws PersistenciaException{}

    public void eliminar(int id) throws PersistenciaException{}

}
