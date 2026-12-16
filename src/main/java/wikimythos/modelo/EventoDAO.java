package wikimythos.modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EventoDAO {

    // consulta q2.8
    private static final String SQL_DE_PERSONAJE = """
            SELECT e.id_evento, o.titulo AS obra, e.canto, e.titulo
            FROM participa pa
            JOIN evento e ON e.id_evento = pa.id_evento
            JOIN obra o   ON o.id_obra = e.id_obra
            WHERE pa.id_personaje = ?
            ORDER BY o.id_obra, e.canto, e.id_evento""";

    // q9.2 (primera)
    private static final String SQL_INSERTAR_EVENTO = """
            INSERT INTO evento (titulo, canto, descripcion, tipo, id_obra, id_region)
            VALUES (?, ?, ?, ?, ?, ?)""";

    // q9.2 (segunda)
    private static final String SQL_INSERTAR_PARTICIPANTE =
            "INSERT INTO participa (id_evento, id_personaje) VALUES (?, ?)";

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

    // alta de evento con participantes, en transacción
    // devuelve el id del evento nuevo.si algo falla, no se guarda nada.
    public int insertar(String titulo, int canto, String descripcion, String tipo,
                        int idObra, Integer idRegion, List<Integer> idsParticipantes)
            throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);   // empieza la transacción
            try {
                int idEvento;
                try (PreparedStatement ps = con.prepareStatement(
                        SQL_INSERTAR_EVENTO, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, titulo);
                    ps.setInt(2, canto);
                    ps.setString(3, descripcion);
                    ps.setString(4, tipo);
                    ps.setInt(5, idObra);
                    ps.setObject(6, idRegion, Types.INTEGER);
                    ps.executeUpdate();

                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        claves.next();
                        idEvento = claves.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_PARTICIPANTE)) {
                    for (int idPersonaje : idsParticipantes) {
                        ps.setInt(1, idEvento);
                        ps.setInt(2, idPersonaje);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                con.commit();               // todo bien: se guarda todo
                return idEvento;
            } catch (SQLException e) {
                con.rollback();             // se deshace todo en caso de fallo
                throw e;
            }
        }
    }
}