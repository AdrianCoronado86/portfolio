package gestor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla incidencias. */
public class IncidenciaDAO {

    public List<Incidencia> listar() throws Exception {
        String sql = """
                SELECT i.id, e.nombre, i.descripcion, i.estado
                FROM incidencias i
                JOIN equipos e ON e.id = i.equipo_id
                ORDER BY i.fecha_alta DESC, i.id DESC
                """;
        List<Incidencia> lista = new ArrayList<>();
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Incidencia(rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("descripcion"), rs.getString("estado")));
            }
        }
        return lista;
    }

    public void abrir(int equipoId, String descripcion) throws Exception {
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO incidencias (equipo_id, descripcion) VALUES (?, ?)")) {
            ps.setInt(1, equipoId);
            ps.setString(2, descripcion);
            ps.executeUpdate();
        }
    }

    public void cambiarEstado(int id, String estado) throws Exception {
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement("UPDATE incidencias SET estado = ? WHERE id = ?")) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void borrar(int id) throws Exception {
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement("DELETE FROM incidencias WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
