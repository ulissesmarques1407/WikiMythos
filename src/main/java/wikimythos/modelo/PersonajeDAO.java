package wikimythos.modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PersonajeDAO {

    // Q1.1: un filtro a null no limita el resultado
    private static final String SQL_BUSCAR = """
            SELECT p.id_personaje, p.nombre_griego, p.nombre_latino, p.tipo, r.nombre AS region
            FROM personaje p
            LEFT JOIN region r ON r.id_region = p.id_region
            WHERE (? IS NULL OR p.nombre_griego LIKE CONCAT('%', ?, '%')
                             OR p.nombre_latino LIKE CONCAT('%', ?, '%'))
              AND (? IS NULL OR p.tipo = ?)
              AND (? IS NULL OR p.id_region = ?)
            ORDER BY p.nombre_griego""";

    // Q2.1
    private static final String SQL_FICHA = """
            SELECT p.id_personaje, p.nombre_griego, p.nombre_latino, p.tipo, p.genero, p.descripcion,
                   r.nombre AS region, r.pueblo, r.bando
            FROM personaje p
            LEFT JOIN region r ON r.id_region = p.id_region
            WHERE p.id_personaje = ?""";

    // Q2.2
    private static final String SQL_ES_SEMIDIOS = """
            SELECT (SELECT tipo FROM personaje WHERE id_personaje = ?) = 'mortal'
               AND EXISTS (SELECT 1
                           FROM es_progenitor ep
                           JOIN personaje pr ON pr.id_personaje = ep.id_progenitor
                           WHERE ep.id_hijo = ? AND pr.tipo = 'dios') AS es_semidios""";

    // Q2.3
    private static final String SQL_EPITETOS = """
            SELECT original, en_espanol
            FROM epiteto
            WHERE id_personaje = ?
            ORDER BY original""";

    // Q2.4
    private static final String SQL_PROGENITORES = """
            SELECT pr.id_personaje, pr.nombre_griego, pr.tipo
            FROM es_progenitor ep
            JOIN personaje pr ON pr.id_personaje = ep.id_progenitor
            WHERE ep.id_hijo = ?
            ORDER BY pr.nombre_griego""";

    // Q2.5
    private static final String SQL_HIJOS = """
            SELECT h.id_personaje, h.nombre_griego, h.tipo
            FROM es_progenitor ep
            JOIN personaje h ON h.id_personaje = ep.id_hijo
            WHERE ep.id_progenitor = ?
            ORDER BY h.nombre_griego""";

    // Q2.6
    private static final String SQL_COLABORACIONES = """
            SELECT 'ayuda a' AS relacion, b.nombre_griego AS otro
            FROM colabora c
            JOIN personaje b ON b.id_personaje = c.id_beneficiario
            WHERE c.id_colaborador = ?
            UNION ALL
            SELECT 'recibe ayuda de', a.nombre_griego
            FROM colabora c
            JOIN personaje a ON a.id_personaje = c.id_colaborador
            WHERE c.id_beneficiario = ?
            ORDER BY relacion, otro""";

    // Q2.7
    private static final String SQL_RIVALES = """
            SELECT o.nombre_griego AS rival
            FROM lucha l
            JOIN personaje o ON o.id_personaje =
                 CASE WHEN l.id_personaje_a = ? THEN l.id_personaje_b ELSE l.id_personaje_a END
            WHERE ? IN (l.id_personaje_a, l.id_personaje_b)
            ORDER BY o.nombre_griego""";

    public List<Personaje> buscar(String nombre, String tipo, Integer idRegion) throws SQLException {
        List<Personaje> personajes = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {

            ps.setString(1, nombre);
            ps.setString(2, nombre);
            ps.setString(3, nombre);
            ps.setString(4, tipo);
            ps.setString(5, tipo);
            ps.setObject(6, idRegion, Types.INTEGER);
            ps.setObject(7, idRegion, Types.INTEGER);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    personajes.add(new Personaje(
                            rs.getInt("id_personaje"),
                            rs.getString("nombre_griego"),
                            rs.getString("nombre_latino"),
                            rs.getString("tipo"),
                            rs.getString("region")));
                }
            }
        }
        return personajes;
    }

    // Ficha completa; null si el id no existe
    public Personaje buscarPorId(int id) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_FICHA)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Personaje(
                        rs.getInt("id_personaje"),
                        rs.getString("nombre_griego"),
                        rs.getString("nombre_latino"),
                        rs.getString("tipo"),
                        rs.getString("region"),
                        rs.getString("genero"),
                        rs.getString("descripcion"),
                        rs.getString("pueblo"),
                        rs.getString("bando"));
            }
        }
    }

    public boolean esSemidios(int id) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ES_SEMIDIOS)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean("es_semidios");
            }
        }
    }

    public List<Epiteto> epitetos(int id) throws SQLException {
        List<Epiteto> epitetos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_EPITETOS)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    epitetos.add(new Epiteto(rs.getString("original"), rs.getString("en_espanol")));
                }
            }
        }
        return epitetos;
    }

    public List<Personaje> progenitores(int id) throws SQLException {
        return listarParientes(SQL_PROGENITORES, id);
    }

    public List<Personaje> hijos(int id) throws SQLException {
        return listarParientes(SQL_HIJOS, id);
    }

    // Q2.4 y Q2.5 tienen las mismas columnas: un solo método para las dos
    private List<Personaje> listarParientes(String sql, int id) throws SQLException {
        List<Personaje> parientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    parientes.add(new Personaje(
                            rs.getInt("id_personaje"),
                            rs.getString("nombre_griego"),
                            null,
                            rs.getString("tipo"),
                            null));
                }
            }
        }
        return parientes;
    }

    // Texto listo para la lista: "ayuda a Aquiles", "recibe ayuda de Atenea"
    public List<String> colaboraciones(int id) throws SQLException {
        List<String> colaboraciones = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_COLABORACIONES)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    colaboraciones.add(rs.getString("relacion") + " " + rs.getString("otro"));
                }
            }
        }
        return colaboraciones;
    }

    public List<String> rivales(int id) throws SQLException {
        List<String> rivales = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_RIVALES)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rivales.add(rs.getString("rival"));
                }
            }
        }
        return rivales;
    }
}