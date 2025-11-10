package com.leandromuzalski.hotel.DAO;

import com.leandromuzalski.hotel.models.Cliente;
import com.leandromuzalski.hotel.util.DataBaseConnection;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteDAO {

    public ObservableList<Cliente> obtenerClientes() throws SQLException {
        ObservableList<Cliente> lista = FXCollections.observableArrayList();

        // 🔹 Consulta que cuenta las reservas de cada cliente
        String sql = """
            SELECT 
                c.id, 
                c.nombre, 
                c.correo, 
                c.telefono,
                COUNT(r.id) AS total_reservas
            FROM clientes c
            LEFT JOIN reservas r ON c.id = r.cliente_id
            GROUP BY c.id, c.nombre, c.correo, c.telefono
        """;

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int totalReservas = rs.getInt("total_reservas");
                boolean esFrecuente = totalReservas > 3; // más de 3 reservas = frecuente

                lista.add(new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("correo"),
                        rs.getString("telefono"),
                        esFrecuente
                ));
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error al obtener clientes", e);
            throw e;
        }

        return lista;
    }

    public boolean registrarCliente(String nombre, String correo, String telefono) throws SQLException {
        String sql = "INSERT INTO clientes (nombre, correo, telefono, frecuente) VALUES (?, ?, ?, 0)";

        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nombre);
            stmt.setString(2, correo);
            stmt.setString(3, telefono);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al registrar cliente", e);
            throw e;
        }
    }

    public boolean eliminarCliente(int clienteId) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarCliente(int id, String nombre, String correo, String telefono) throws SQLException {
        String sql = "UPDATE clientes SET nombre = ?, correo = ?, telefono = ? WHERE id = ?";
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nombre);
            stmt.setString(2, correo);
            stmt.setString(3, telefono);
            stmt.setInt(4, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar cliente", e);
            throw e;
        }
    }
}


