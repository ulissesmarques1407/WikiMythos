package wikimythos.modelo;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Abre conexiones con los datos de db.properties
public class ConexionBD {

    private static Properties config;

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        if (config == null) {
            config = cargarConfiguracion();
        }
        return DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.usuario"),
                config.getProperty("db.contrasena"));
    }

    private static Properties cargarConfiguracion() throws SQLException {
        Properties p = new Properties();
        try (InputStream entrada = ConexionBD.class.getResourceAsStream("/db.properties")) {
            if (entrada == null) {
                throw new SQLException("Falta db.properties: copia db.properties.example");
            }
            p.load(entrada);
        } catch (IOException e) {
            throw new SQLException("No se puede leer db.properties", e);
        }
        return p;
    }
}