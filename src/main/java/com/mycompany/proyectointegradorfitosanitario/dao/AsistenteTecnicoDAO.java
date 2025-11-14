package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.AsistenteTecnico;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AsistenteTecnicoDAO {

    // ===== INSERTAR =====
    public boolean insertar(AsistenteTecnico asistente) {
        String sql = """
            INSERT INTO asistentes_tecnicos 
            (id, identificacion, nombre, telefono, correo, tarjeta_profesional, tipo, usuario_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Conversión de UUID -> String
            stmt.setString(1, asistente.getId().toString());
            stmt.setString(2, asistente.getIdentificacion());
            stmt.setString(3, asistente.getNombre());
            stmt.setString(4, asistente.getTelefono());
            stmt.setString(5, asistente.getCorreo());
            stmt.setString(6, asistente.getTarjetaProfesional());
            stmt.setString(7, asistente.getTipo());
            stmt.setString(8, asistente.getId().toString()); // mismo ID como usuario_id

            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("✅ Asistente insertado correctamente: " + asistente.getNombre());
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar asistente: " + e.getMessage());
        }

        return false;
    }

    // ===== BUSCAR POR IDENTIFICACIÓN =====
    public AsistenteTecnico buscarPorIdentificacion(String identificacion) {
        String sql = """
            SELECT id, identificacion, nombre, telefono, correo, tarjeta_profesional, tipo, fecha_registro 
            FROM asistentes_tecnicos WHERE identificacion = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, identificacion);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) return mapear(rs);

        } catch (SQLException e) {
            System.err.println("❌ Error al buscar asistente: " + e.getMessage());
        }

        return null;
    }

    // ===== LISTAR TODOS =====
    public List<AsistenteTecnico> listarTodos() {
        List<AsistenteTecnico> asistentes = new ArrayList<>();
        String sql = """
            SELECT id, identificacion, nombre, telefono, correo, tarjeta_profesional, tipo, fecha_registro 
            FROM asistentes_tecnicos ORDER BY nombre ASC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) asistentes.add(mapear(rs));

            System.out.println("✅ Se encontraron " + asistentes.size() + " asistentes");

        } catch (SQLException e) {
            System.err.println("❌ Error al listar asistentes: " + e.getMessage());
        }

        return asistentes;
    }

    // ===== ACTUALIZAR =====
    public boolean actualizar(AsistenteTecnico asistente) {
        String sql = """
            UPDATE asistentes_tecnicos 
            SET nombre = ?, telefono = ?, correo = ?, tarjeta_profesional = ?, tipo = ? 
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, asistente.getNombre());
            stmt.setString(2, asistente.getTelefono());
            stmt.setString(3, asistente.getCorreo());
            stmt.setString(4, asistente.getTarjetaProfesional());
            stmt.setString(5, asistente.getTipo());
            stmt.setString(6, asistente.getId().toString());

            int filas = stmt.executeUpdate();

            if (filas > 0) {
                System.out.println("✅ Asistente actualizado correctamente");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar asistente: " + e.getMessage());
        }

        return false;
    }

    // ===== ELIMINAR =====
    public boolean eliminar(UUID id) {
        String sql = "DELETE FROM asistentes_tecnicos WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id.toString());
            int filas = stmt.executeUpdate();

            if (filas > 0) {
                System.out.println("✅ Asistente eliminado correctamente");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar asistente: " + e.getMessage());
        }

        return false;
    }

    // ===== BUSCAR POR usuario_id =====
    public AsistenteTecnico buscarPorUsuarioId(UUID usuarioId) {
        String sql = """
            SELECT id, identificacion, nombre, telefono, correo, tarjeta_profesional, tipo, usuario_id, fecha_registro 
            FROM asistentes_tecnicos WHERE usuario_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuarioId.toString());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                AsistenteTecnico asistente = mapear(rs);
                System.out.println("✅ Asistente encontrado: " + asistente.getNombre());
                return asistente;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al buscar por usuario_id: " + e.getMessage());
        }

        return null;
    }

    // ===== MAPEO =====
    private AsistenteTecnico mapear(ResultSet rs) throws SQLException {
        return new AsistenteTecnico(
            UUID.fromString(rs.getString("id")),
            rs.getString("identificacion"),
            rs.getString("nombre"),
            rs.getString("telefono"),
            rs.getString("correo"),
            rs.getString("tarjeta_profesional"),
            rs.getString("tipo"),
            rs.getTimestamp("fecha_registro").toLocalDateTime()
        );
    }
}
