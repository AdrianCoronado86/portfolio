package gestor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexion {
    public static Connection abrir() throws SQLException, IOException {
        Properties config = new Properties();
        try (InputStream entrada = Files.newInputStream(Path.of("config.properties"))) {
            config.load(entrada);
        }
        return DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.usuario"),
                config.getProperty("db.clave"));
    }
}
