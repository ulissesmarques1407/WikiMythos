package wikimythos.modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RegionDAO {

    // Q1.2
    private static final String SQL_LISTAR =
            "SELECT id_region, nombre FROM region ORDER BY nombre";

    public List<Region> listar() throws SQLException {
        List<Region> regiones = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                regiones.add(new Region(rs.getInt("id_region"), rs.getString("nombre")));
            }
        }
        return regiones;
    }
}