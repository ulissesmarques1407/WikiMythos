package wikimythos.modelo;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Pantalla 3: llama a los procedimientos de la etapa 8
public class ArbolDAO {

    public List<Vinculo> descendientes(int idPersonaje) throws SQLException {
        return llamar("{call sp_descendientes(?)}", idPersonaje);
    }

    public List<Vinculo> antepasados(int idPersonaje) throws SQLException {
        return llamar("{call sp_antepasados(?)}", idPersonaje);
    }

    // Los dos procedimientos devuelven las mismas columnas
    private List<Vinculo> llamar(String llamada, int idPersonaje) throws SQLException {
        List<Vinculo> vinculos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             CallableStatement cs = con.prepareCall(llamada)) {
            cs.setInt(1, idPersonaje);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    vinculos.add(new Vinculo(
                            rs.getInt("nivel"),
                            rs.getInt("id_progenitor"),
                            rs.getString("progenitor"),
                            rs.getInt("id_hijo"),
                            rs.getString("hijo")));
                }
            }
        }
        return vinculos;
    }
}