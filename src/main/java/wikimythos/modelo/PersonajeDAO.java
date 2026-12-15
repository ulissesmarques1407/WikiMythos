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
}