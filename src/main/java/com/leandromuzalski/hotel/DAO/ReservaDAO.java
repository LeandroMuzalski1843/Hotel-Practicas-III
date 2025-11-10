package com.leandromuzalski.hotel.DAO;

import com.leandromuzalski.hotel.models.Reserva;
import com.leandromuzalski.hotel.util.DataBaseConnection;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;

public class ReservaDAO {

    public ObservableList<Reserva> obtenerReservas() throws SQLException {
        ObservableList<Reserva> reservas = FXCollections.observableArrayList();

        String sql = """
        SELECT r.*, c.nombre AS nombre_cliente, h.tipo AS nombre_habitacion
        FROM reservas r
        JOIN clientes c ON r.cliente_id = c.id
        JOIN habitaciones h ON r.habitacion_id = h.id
    """;

        try (Connection conn =DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Reserva reserva = new Reserva(
                        rs.getInt("id"),
                        rs.getInt("cliente_id"),
                        rs.getInt("habitacion_id"),
                        rs.getDate("fecha_entrada").toLocalDate(),
                        rs.getDate("fecha_salida").toLocalDate(),
                        rs.getDouble("abono_inicial"),
                        rs.getDouble("total"),
                        rs.getString("estado"),
                        rs.getString("nombre_cliente"),
                        rs.getString("nombre_habitacion")
                );
                reservas.add(reserva);
            }
        }
        return reservas;
    }


    // Agregar nueva reserva
    public boolean agregarReserva(Reserva reserva) throws SQLException {
        String sql = "INSERT INTO reservas (cliente_id, habitacion_id, fecha_entrada, fecha_salida, estado, abono_inicial, total) " +
                "VALUES (?, ?, ?, ?, 'Pendiente', ?, ?)";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, reserva.getClienteId());
            ps.setInt(2, reserva.getHabitacionId());
            ps.setDate(3, Date.valueOf(reserva.getFechaEntrada()));
            ps.setDate(4, Date.valueOf(reserva.getFechaSalida()));
            ps.setDouble(5, reserva.getAbonoInicial());
            ps.setDouble(6, reserva.getTotal());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                // Marcar habitación como Ocupada
                String updateHab = "UPDATE habitaciones SET estado = 'Ocupada' WHERE id = ?";
                try (PreparedStatement ps2 = con.prepareStatement(updateHab)) {
                    ps2.setInt(1, reserva.getHabitacionId());
                    ps2.executeUpdate();
                }
                return true;
            }
        }
        return false;
    }

    // Actualizar estado de una reserva
    public boolean actualizarEstado(int idReserva, String nuevoEstado) throws SQLException {
        String sql = "UPDATE reservas SET estado = ? WHERE id = ?";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, idReserva);

            int filas = ps.executeUpdate();

            if (filas > 0) {
                LoggerUtil.info("Estado de reserva actualizado a '" + nuevoEstado + "'. ID: " + idReserva);
                return true;
            } else {
                LoggerUtil.warn("No se encontró la reserva con ID: " + idReserva);
            }
        }
        return false;
    }

    // Liberar habitaciones vencidas automáticamente
    public void liberarHabitacionesVencidas() throws SQLException {
        String sql = """
        UPDATE habitaciones h
        JOIN reservas r ON h.id = r.habitacion_id
        SET h.estado = 'Disponible', r.estado = 'Finalizada'
        WHERE r.fecha_salida < CURDATE()
        AND r.estado = 'Confirmada';
        """;

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int filas = ps.executeUpdate();
            if (filas > 0) {
                LoggerUtil.info("Habitaciones liberadas automáticamente: " + filas);
            }
        }
    }

    // Liberar habitación por salida del cliente
    public boolean liberarHabitacion(int reservaId) throws SQLException {
        String sql = """
        UPDATE habitaciones h
        JOIN reservas r ON h.id = r.habitacion_id
        SET h.estado = 'Disponible', r.estado = 'Finalizada'
        WHERE r.id = ?;
        """;

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, reservaId);
            return ps.executeUpdate() > 0;
        }
    }

    // Verificar disponibilidad de habitación
    public boolean habitacionDisponible(int idHabitacion, LocalDate entrada, LocalDate salida) throws SQLException {
        String sql = """
            SELECT COUNT(*) 
            FROM reservas 
            WHERE habitacion_id = ? 
              AND estado != 'Cancelada' 
              AND (
                    (? BETWEEN fecha_entrada AND fecha_salida)
                 OR (? BETWEEN fecha_entrada AND fecha_salida)
                 OR (fecha_entrada BETWEEN ? AND ?)
                 OR (fecha_salida BETWEEN ? AND ?)
              )
            """;

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idHabitacion);
            ps.setDate(2, Date.valueOf(entrada));
            ps.setDate(3, Date.valueOf(salida));
            ps.setDate(4, Date.valueOf(entrada));
            ps.setDate(5, Date.valueOf(salida));
            ps.setDate(6, Date.valueOf(entrada));
            ps.setDate(7, Date.valueOf(salida));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        }
        return false;
    }

    // Eliminar una reserva y liberar la habitación
    public boolean eliminarReserva(int reservaId, int habitacionId) throws SQLException {
        String liberarHabitacion = "UPDATE habitaciones SET estado = 'Disponible' WHERE id = ?";
        String eliminarReserva = "DELETE FROM reservas WHERE id = ?";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps1 = con.prepareStatement(liberarHabitacion);
             PreparedStatement ps2 = con.prepareStatement(eliminarReserva)) {

            // 1️⃣ Liberar la habitación
            ps1.setInt(1, habitacionId);
            ps1.executeUpdate();

            // 2️⃣ Eliminar la reserva
            ps2.setInt(1, reservaId);
            int filas = ps2.executeUpdate();

            if (filas > 0) {
                LoggerUtil.info("Reserva eliminada correctamente. ID: " + reservaId);
                return true;
            } else {
                LoggerUtil.warn("No se encontró la reserva con ID: " + reservaId);
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error al eliminar reserva", e);
            throw e;
        }
        return false;
    }

    // ✅ Finalizar una reserva confirmada de manera inmediata y liberar la habitación
    public boolean finalizarReservaForzada(int reservaId, int habitacionId) throws SQLException {
        String sql = """
        UPDATE habitaciones h
        JOIN reservas r ON h.id = r.habitacion_id
        SET h.estado = 'Disponible', r.estado = 'Finalizada'
        WHERE r.id = ? AND r.habitacion_id = ?;
    """;

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, reservaId);
            ps.setInt(2, habitacionId);

            int filas = ps.executeUpdate();
            if (filas > 0) {
                LoggerUtil.info("Reserva finalizada forzosamente. ID: " + reservaId);
                return true;
            } else {
                LoggerUtil.warn("No se pudo finalizar la reserva con ID: " + reservaId);
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error al finalizar reserva forzada", e);
            throw e;
        }
        return false;
    }

    // Actualizar una reserva existente
    public boolean actualizarReserva(Reserva reserva) throws SQLException {
        String sql = """
        UPDATE reservas 
        SET cliente_id = ?, habitacion_id = ?, fecha_entrada = ?, fecha_salida = ?, 
            abono_inicial = ?, total = ?
        WHERE id = ?
        """;

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, reserva.getClienteId());
            ps.setInt(2, reserva.getHabitacionId());
            ps.setDate(3, Date.valueOf(reserva.getFechaEntrada()));
            ps.setDate(4, Date.valueOf(reserva.getFechaSalida()));
            ps.setDouble(5, reserva.getAbonoInicial());
            ps.setDouble(6, reserva.getTotal());
            ps.setInt(7, reserva.getReservaId());

            return ps.executeUpdate() > 0;
        }
    }

    // Verificar disponibilidad excluyendo la misma reserva (para editar)
    public boolean habitacionDisponibleParaEditar(int idHabitacion, LocalDate entrada, LocalDate salida, int idReservaActual) throws SQLException {
        String sql = """
        SELECT COUNT(*) 
        FROM reservas 
        WHERE habitacion_id = ? 
          AND id != ? 
          AND estado != 'Cancelada'
          AND (
                (? BETWEEN fecha_entrada AND fecha_salida)
             OR (? BETWEEN fecha_entrada AND fecha_salida)
             OR (fecha_entrada BETWEEN ? AND ?)
             OR (fecha_salida BETWEEN ? AND ?)
          )
        """;

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idHabitacion);
            ps.setInt(2, idReservaActual);
            ps.setDate(3, Date.valueOf(entrada));
            ps.setDate(4, Date.valueOf(salida));
            ps.setDate(5, Date.valueOf(entrada));
            ps.setDate(6, Date.valueOf(salida));
            ps.setDate(7, Date.valueOf(entrada));
            ps.setDate(8, Date.valueOf(salida));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        }
        return false;
    }

}

