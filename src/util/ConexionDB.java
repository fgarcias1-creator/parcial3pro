package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * UTILIDAD - Conexión a Oracle (SQL*Plus)
 * Patrón Singleton para gestionar la conexión JDBC.
 * Arquitectura MVC - Capa Utilidades
 *
 * Requisito: ojdbc11.jar en el classpath del proyecto NetBeans
 * Descargar en: https://www.oracle.com/database/technologies/appdev/jdbc.html
 */
public class ConexionDB {

    // ── Parámetros de conexión — EDITAR SEGÚN TU ORACLE ───
    private static final String DRIVER = "oracle.jdbc.OracleDriver";
    private static final String URL    = "jdbc:oracle:thin:@192.168.254.215:1521:orcl";
    private static final String USUARIO= "parcialpro3";   // tu usuario Oracle
    private static final String CLAVE  = "parcialpro3";           // tu contraseña Oracle
    // ──────────────────────────────────────────────────────

    private static Connection conexion = null;

    /** Constructor privado — Singleton */
    private ConexionDB() {}

    /**
     * Retorna la conexión activa; la crea si no existe o está cerrada.
     */
    public static Connection getConexion() throws SQLException {
        try {
            if (conexion == null || conexion.isClosed()) {
                Class.forName(DRIVER);
                conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
                conexion.setAutoCommit(false);
                System.out.println("[DB] Conexión Oracle establecida correctamente.");
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver Oracle no encontrado. " +
                "Agrega ojdbc11.jar a las Librerías del proyecto en NetBeans.\n" + e.getMessage());
        }
        return conexion;
    }

    /** Cierra la conexión de forma segura. */
    public static void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                conexion = null;
                System.out.println("[DB] Conexión Oracle cerrada.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error al cerrar conexión: " + e.getMessage());
        }
    }

    /** Realiza commit de la transacción actual. */
    public static void commit() throws SQLException {
        if (conexion != null) conexion.commit();
    }

    /** Realiza rollback de la transacción actual. */
    public static void rollback() {
        try {
            if (conexion != null) conexion.rollback();
        } catch (SQLException e) {
            System.err.println("[DB] Rollback fallido: " + e.getMessage());
        }
    }

    /** Verifica si la conexión está activa. */
    public static boolean isConectado() {
        try {
            return conexion != null && !conexion.isClosed() && conexion.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }
}
