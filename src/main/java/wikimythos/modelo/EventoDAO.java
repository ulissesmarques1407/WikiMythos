package wikimythos.modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EventoDAO {

    // q2.8
    private static final String SQL_DE_PERSONAJE = """
            SELECT e.id_evento, o.titulo AS obra, e.canto, e.titulo
            FROM participa pa
            JOIN evento e ON e.id_evento = pa.id_evento
            JOIN obra o   ON o.id_obra = e.id_obra
            WHERE pa.id_personaje = ?
            ORDER BY o.id_obra, e.canto, e.id_evento""";

    public List<Evento> dePersonaje(int idPersonaje) throws SQLException {
        List<Evento> eventos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_DE_PERSONAJE)) {
            ps.setInt(1, idPersonaje);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    eventos.add(new Evento(
                            rs.getInt("id_evento"),
                            rs.getString("obra"),
                            rs.getInt("canto"),
                            rs.getString("titulo")));
                }
            }
        }
        return eventos;
    }
}