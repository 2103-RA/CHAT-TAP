package app.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Patrón Singleton para gestionar la conexión JDBC con MariaDB/MySQL.
 * Lee las credenciales desde config.properties en la raíz del proyecto.
 */
public final class Conexion {

    private static final String ARCHIVO_CONFIG = "config.properties";
    private static Conexion instancia;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private Conexion() {
        Properties props = cargarPropiedades();
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password", "");

        if (this.url == null || this.user == null) {
            throw new IllegalStateException("Faltan db.url o db.user en " + ARCHIVO_CONFIG);
        }
    }

    public static synchronized Conexion getInstancia() {
        if (instancia == null) {
            instancia = new Conexion();
        }
        return instancia;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }

    public synchronized void cerrar() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }

    private Properties cargarPropiedades() {
        Properties props = new Properties();
        Path rutaLocal = Path.of(ARCHIVO_CONFIG);
        try {
            if (Files.exists(rutaLocal)) {
                try (InputStream in = Files.newInputStream(rutaLocal)) {
                    props.load(in);
                }
            } else {
                try (InputStream in = Conexion.class.getClassLoader().getResourceAsStream(ARCHIVO_CONFIG)) {
                    if (in == null) {
                        throw new IllegalStateException(
                                "No se encontró " + ARCHIVO_CONFIG + ". Copia config.example.properties como config.properties.");
                    }
                    props.load(in);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error al leer " + ARCHIVO_CONFIG, e);
        }
        return props;
    }
}