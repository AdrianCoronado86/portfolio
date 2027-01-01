package gestor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla equipos. */
public class EquipoDAO {

    public List<Equipo> listar() throws Exception {
        List<Equipo> equipos = new ArrayList<>();
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT id, nombre, ubicacion FROM equipos ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                equipos.add(new Equipo(rs.getInt("id"), rs.getString("nombre"), rs.getString("ubicacion")));
            }
        }
        return equipos;
    }

    public void insertar(String nombre, String ubicacion) throws Exception {
        ejecutar("INSERT INTO equipos (nombre, ubicacion) VALUES (?, ?)", nombre, ubicacion);
    }

    public void actualizar(int id, String nombre, String ubicacion) throws Exception {
        ejecutar("UPDATE equipos SET nombre = ?, ubicacion = ? WHERE id = ?", nombre, ubicacion, id);
    }

    public void borrar(int id) throws Exception {
        ejecutar("DELETE FROM equipos WHERE id = ?", id);
    }

    private void ejecutar(String sql, Object... valores) throws Exception {
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }
            ps.executeUpdate();
        }
    }
}
