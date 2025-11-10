package com.leandromuzalski.hotel.DAO;


import com.leandromuzalski.hotel.models.Habitacion;
import com.leandromuzalski.hotel.util.LoggerUtil;
import com.leandromuzalski.hotel.util.DataBaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class HabitacionDAO {

    // Obtener todas las habitaciones
    public ObservableList<Habitacion> obtenerHabitaciones() throws SQLException {
        ObservableList<Habitacion> lista = FXCollections.observableArrayList();
        String sql = "SELECT id, capacidad, tipo, tipo_cama, caracteristicas, precio, estado FROM habitaciones";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Habitacion h = new Habitacion(
                        rs.getInt("id"),
                        rs.getInt("capacidad"),
                        rs.getString("tipo"),
                        rs.getString("tipo_cama"),
                        rs.getString("caracteristicas"),
                        rs.getDouble("precio"),
                        rs.getString("estado")
                );
                lista.add(h);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Error al obtener habitaciones", e);
            throw e;
        }
        return lista;
    }

    // Obtener solo habitaciones disponibles
    public ObservableList<Habitacion> obtenerHabitacionesDisponibles() throws SQLException {
        ObservableList<Habitacion> lista = FXCollections.observableArrayList();
        String sql = "SELECT id, capacidad, tipo, tipo_cama, caracteristicas, precio, estado FROM habitaciones WHERE estado = 'Disponible'";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Habitacion h = new Habitacion(
                        rs.getInt("id"),
                        rs.getInt("capacidad"),
                        rs.getString("tipo"),
                        rs.getString("tipo_cama"),
                        rs.getString("caracteristicas"),
                        rs.getDouble("precio"),
                        rs.getString("estado")
                );
                lista.add(h);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Error al obtener habitaciones disponibles", e);
            throw e;
        }
        return lista;
    }

    // Cambiar estado de una habitación
    public boolean actualizarEstadoHabitacion(int idHabitacion, String nuevoEstado) throws SQLException {
        String sql = "UPDATE habitaciones SET estado = ? WHERE id = ?";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, idHabitacion);

            int filas = ps.executeUpdate();
            if (filas > 0) {
                LoggerUtil.info("Estado de habitación actualizado a '" + nuevoEstado + "' (ID: " + idHabitacion + ")");
                return true;
            } else {
                LoggerUtil.warn("No se encontró la habitación con ID: " + idHabitacion);
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar estado de habitación", e);
            throw e;
        }
        return false;
    }

    // Agregar nueva habitación
    public boolean agregarHabitacion(Habitacion habitacion) throws SQLException {
        String sql = "INSERT INTO habitaciones (capacidad, tipo, tipo_cama, caracteristicas, precio, estado) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, habitacion.getCapacidad());
            ps.setString(2, habitacion.getTipo());
            ps.setString(3, habitacion.getTipoCama());
            ps.setString(4, habitacion.getCaracteristicas());
            ps.setDouble(5, habitacion.getPrecio());
            ps.setString(6, "Disponible"); // ✅ siempre inicia en "Disponible"

            int filas = ps.executeUpdate();

            if (filas > 0) {
                LoggerUtil.info("Habitación agregada correctamente: " + habitacion.getTipo());
                return true;
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error al agregar habitación", e);
            throw e;
        }
        return false;
    }


    // Editar una habitación existente (sin modificar estado)
    public boolean actualizarHabitacion(Habitacion habitacion) throws SQLException {
        String sql = "UPDATE habitaciones SET capacidad = ?, tipo = ?, tipo_cama = ?, caracteristicas = ?, precio = ? WHERE id = ?";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, habitacion.getCapacidad());
            ps.setString(2, habitacion.getTipo());
            ps.setString(3, habitacion.getTipoCama());
            ps.setString(4, habitacion.getCaracteristicas());
            ps.setDouble(5, habitacion.getPrecio());
            ps.setInt(6, habitacion.getHabitacionId());

            int filas = ps.executeUpdate();

            if (filas > 0) {
                LoggerUtil.info("Habitación actualizada correctamente. ID: " + habitacion.getHabitacionId());
                return true;
            } else {
                LoggerUtil.warn("No se encontró la habitación con ID: " + habitacion.getHabitacionId());
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar habitación", e);
            throw e;
        }
        return false;
    }


    // Eliminar una habitación
    public boolean eliminarHabitacion(int idHabitacion) throws SQLException {
        String sql = "DELETE FROM habitaciones WHERE id = ?";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idHabitacion);
            int filas = ps.executeUpdate();

            if (filas > 0) {
                LoggerUtil.info("Habitación eliminada correctamente. ID: " + idHabitacion);
                return true;
            } else {
                LoggerUtil.warn("No se encontró habitación para eliminar con ID: " + idHabitacion);
            }

        } catch (SQLException e) {
            LoggerUtil.error("Error al eliminar habitación con ID: " + idHabitacion, e);
            throw e;
        }
        return false;
    }
}
