package com.stackio.academy.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Proveedor de conexiones JDBC hacia MySQL 8.
 * Lee exclusivamente las variables de entorno DB_URL, DB_USER y DB_PASS
 * sin almacenar credenciales en el código fuente.
 */
public final class ConexionDB {

    private static final String ENV_URL = "DB_URL";
    private static final String ENV_USER = "DB_USER";
    private static final String ENV_PASS = "DB_PASS";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontró el driver JDBC de MySQL.", e);
        }
    }

    private ConexionDB() {
        // Clase utilitaria; no debe instanciarse.
    }

    /**
     * Abre una nueva conexión JDBC utilizando las variables de entorno configuradas.
     *
     * @return conexión activa hacia la base de datos MySQL.
     * @throws SQLException si ocurre un error de conexión o faltan variables requeridas.
     */
    public static Connection obtenerConexion() throws SQLException {
        String url = obtenerVariableObligatoria(ENV_URL);
        String usuario = obtenerVariableObligatoria(ENV_USER);
        String clave = System.getenv(ENV_PASS);
        if (clave == null) {
            throw new SQLException("La variable de entorno DB_PASS no está definida.");
        }
        return DriverManager.getConnection(url, usuario, clave);
    }

    /**
     * Verifica si las variables de entorno mínimas de base de datos están configuradas.
     *
     * @return true si DB_URL, DB_USER y DB_PASS existen y no están vacías en URL/USER.
     */
    public static boolean estaConfigurada() {
        String url = System.getenv(ENV_URL);
        String usuario = System.getenv(ENV_USER);
        String clave = System.getenv(ENV_PASS);
        return url != null && !url.isBlank()
                && usuario != null && !usuario.isBlank()
                && clave != null;
    }

    private static String obtenerVariableObligatoria(String nombre) throws SQLException {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            throw new SQLException("La variable de entorno " + nombre + " no está configurada.");
        }
        return valor;
    }
}
