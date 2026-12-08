package com.example.andescargologistica.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static final String ARCHIVO_CONFIG = "/db.properties";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        try (InputStream in = ConexionBD.class.getResourceAsStream(ARCHIVO_CONFIG)) {
            if (in == null) {
                throw new SQLException("No se encontró el archivo db.properties en src/main/resources.");
            }
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("Error al leer la configuración de db.properties.", e);
        }

        String url = obtenerPropiedad(props, "db.url", "url");
        String usuario = obtenerPropiedad(props, "db.user", "user");
        String clave = obtenerPropiedad(props, "db.password", "password");

        return DriverManager.getConnection(url, usuario, clave);
    }

    private static String obtenerPropiedad(Properties props, String clavePrincipal, String claveAlternativa) {
        String valor = props.getProperty(clavePrincipal);
        if (valor == null) {
            valor = props.getProperty(claveAlternativa, "");
        }
        return valor.trim();
    }
}
