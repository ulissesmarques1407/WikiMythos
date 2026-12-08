package wikimythos.modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ObraDAO {

    // Q4.2
    private static final String SQL_LISTAR =
            "SELECT id_obra, titulo FROM obra ORDER BY id_obra";

    public List<Obra> listar() throws SQLException {
        List<Obra> obras = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                obras.add(new Obra(rs.getInt("id_obra"), rs.getString("titulo")));
            }
        }
        return obras;
    }
}