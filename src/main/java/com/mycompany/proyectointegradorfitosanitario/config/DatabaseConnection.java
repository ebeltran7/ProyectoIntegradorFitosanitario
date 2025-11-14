package com.mycompany.proyectointegradorfitosanitario.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Conexión al servidor Oracle de la universidad
    private static final String URL = "jdbc:oracle:thin:@192.168.254.215:1521:orcl";
    private static final String USER = "proyectoi";
    private static final String PASSWORD = "proyecto1";

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Conexión exitosa al servidor Oracle de la universidad");
            }
            return connection;
        } catch (ClassNotFoundException e) {
            throw new SQLException("❌ No se encontró el driver JDBC de Oracle", e);
        } catch (SQLException e) {
            System.err.println("❌ ERROR: No se pudo conectar al servidor Oracle");
            System.err.println("   Verifica que estás dentro de la red universitaria (Wi-Fi o cable U)");
            System.err.println("   Mensaje: " + e.getMessage());
            throw e;
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔒 Conexión cerrada correctamente.");
            }
        } catch (SQLException e) {
            System.err.println("⚠️ Error al cerrar conexión: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        System.out.println("🧪 PROBANDO CONEXIÓN A ORACLE (RED UNIVERSITARIA)...\n");
        try (Connection conn = getConnection()) {
            System.out.println("\n🎉 ¡CONEXIÓN EXITOSA!");
            System.out.println("================================");
            System.out.println("Usuario: " + conn.getMetaData().getUserName());
            System.out.println("Base de datos: " + conn.getMetaData().getDatabaseProductVersion());
            System.out.println("================================");
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeConnection();
        }
    }
}
