package com.leandromuzalski.hotel.DAO;

import com.leandromuzalski.hotel.util.DataBaseConnection;
import com.leandromuzalski.hotel.util.LoggerUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class HomeDAO {

    public int obtenerTotalClientes() throws SQLException {
        String sql = "SELECT COUNT(*) FROM clientes";
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al obtener total de clientes", e);
            throw e;
        }
    }

    public int obtenerHabitacionesDisponibles() throws SQLException {
        String sql = "SELECT COUNT(*) FROM habitaciones WHERE estado = 'Disponible'";
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al obtener habitaciones disponibles", e);
            throw e;
        }
    }

    public int obtenerReservasActivas() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservas WHERE estado = 'Pendiente' OR estado = 'Confirmada'";
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al obtener reservas activas", e);
            throw e;
        }
    }

    /**
     * Retorna un mapa con el nombre del mes y el porcentaje de ocupación
     * (habitaciones reservadas / total * 100).
     */
    public Map<String, Double> obtenerOcupacionPorMes() throws SQLException {
        Map<String, Double> datos = new LinkedHashMap<>();

        String sql = """
            SELECT 
                MONTHNAME(fecha_entrada) AS mes,
                (COUNT(DISTINCT habitacion_id) / (SELECT COUNT(*) FROM habitaciones) * 100) AS porcentaje_ocupacion
            FROM reservas
            WHERE YEAR(fecha_entrada) = YEAR(CURDATE())
            GROUP BY MONTH(fecha_entrada)
            ORDER BY MONTH(fecha_entrada)
        """;

        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                datos.put(rs.getString("mes"), rs.getDouble("porcentaje_ocupacion"));
            }

        } catch (SQLException e) {
            LoggerUtil.error("Error al obtener ocupación por mes", e);
            throw e;
        }

        return datos;
    }
}
