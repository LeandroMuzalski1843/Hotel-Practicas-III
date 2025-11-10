package com.leandromuzalski.hotel.DAO;

import com.leandromuzalski.hotel.models.Usuario;
import com.leandromuzalski.hotel.util.DataBaseConnection;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public ObservableList<Usuario> obtenerUsuarios() throws SQLException {
        ObservableList<Usuario> lista = FXCollections.observableArrayList();
        Connection con = DataBaseConnection.getConnection();
        String sql = "SELECT id, nombre, password, rol FROM usuarios";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            lista.add(new Usuario(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("password"),
                    rs.getString("rol")
            ));
        }

        rs.close();
        ps.close();
        con.close();

        return lista;
    }


    public boolean registrarUsuario(String nombre, String password, String rol) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, password, rol) VALUES (?, ?, ?)";

        // Encriptar la contraseña
        String hashedPass = BCrypt.hashpw(password, BCrypt.gensalt());

        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nombre);
            stmt.setString(2, hashedPass);
            stmt.setString(3, rol);

            int filasInsertadas = stmt.executeUpdate();

            if (filasInsertadas > 0) {
                LoggerUtil.info("Usuario registrado correctamente: " + nombre);
                return true;
            } else {
                LoggerUtil.warn("No se pudo registrar el usuario: " + nombre);
                return false;
            }

        } catch (SQLException ex) {
            LoggerUtil.error("Error al registrar usuario: " + nombre, ex);
            throw ex;
        }
    }

    public Usuario obtenerUsuario(String nombre) {
        String consulta = "SELECT id, password, rol FROM usuarios WHERE nombre = ? LIMIT 1";

        try (Connection conn = DataBaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(consulta);
            stmt.setString(1, nombre);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String passwordEncriptada = rs.getString("password");
                String rol = rs.getString("rol");
                return new Usuario(id, nombre, passwordEncriptada, rol);
            }
        } catch (SQLException ex) {
            LoggerUtil.error("Error al obtener usuario desde la base de datos.", ex);
        }

        return null;
    }


    public Usuario comprobarLogin(String nombre, String password) {
        // Obtener el usuario de la BD por el nombre buscado
        Usuario usuario = obtenerUsuario(nombre);

        // Si el usuario existe en la BD...
        if (usuario != null) {
            // Comparamos la contrasenia ingresada con la contrasenia encriptada en la BD
            if (BCrypt.checkpw(password, usuario.getContrasenia())) {
                return usuario; // Login exitoso: devuelve el objeto Usuario
            }
        }
        // Por defecto, devolvemos null si no existe el usuario o la contrasenia es incorrecta
        return null;
    }

    public List<Usuario> obtenerOtrosUsuarios(int excluidoId) throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        // Asumimos que la BD tiene la tabla 'usuarios' con 'id' y 'nombre'
        String consulta = "SELECT id, nombre FROM usuarios WHERE id != ?";

        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(consulta)) {

            stmt.setInt(1, excluidoId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String nombre = rs.getString("nombre");
                    // Aquí solo necesitamos el ID y el nombre para el ComboBox
                    /*
                    usuarios.add(new Usuario(id, nombre, ""));

                     */
                }
            }
        }
        return usuarios;
    }

    public boolean actualizarUsuario(Usuario usuario, String nuevaContrasenia) throws SQLException {
        // Si no hay nueva contraseña, armamos el SQL sin el campo password
        String sql;
        boolean actualizarPassword = (nuevaContrasenia != null && !nuevaContrasenia.isEmpty());

        if (actualizarPassword) {
            sql = "UPDATE usuarios SET nombre = ?, password = ?, rol = ? WHERE id = ?";
        } else {
            sql = "UPDATE usuarios SET nombre = ?, rol = ? WHERE id = ?";
        }

        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNombreUsuario());

            if (actualizarPassword) {
                String passwordHasheado = BCrypt.hashpw(nuevaContrasenia, BCrypt.gensalt());
                stmt.setString(2, passwordHasheado);
                stmt.setString(3, usuario.getRol());
                stmt.setInt(4, usuario.getUsuarioId());
            } else {
                stmt.setString(2, usuario.getRol());
                stmt.setInt(3, usuario.getUsuarioId());
            }

            int filas = stmt.executeUpdate();

            if (filas > 0) {
                LoggerUtil.info("Usuario actualizado correctamente: " + usuario.getNombreUsuario());
                return true;
            } else {
                LoggerUtil.warn("No se actualizó ningún usuario con ID: " + usuario.getUsuarioId());
                return false;
            }

        } catch (SQLException ex) {
            LoggerUtil.error("Error al actualizar usuario: " + usuario.getNombreUsuario(), ex);
            throw ex;
        }
    }

    public boolean eliminarUsuario(int idUsuario) throws SQLException {
        String sql = "DELETE FROM usuarios WHERE id = ?";

        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                LoggerUtil.info("Usuario eliminado correctamente. ID: " + idUsuario);
                return true;
            } else {
                LoggerUtil.warn("No se encontró usuario para eliminar con ID: " + idUsuario);
                return false;
            }

        } catch (SQLException ex) {
            LoggerUtil.error("Error al eliminar usuario con ID: " + idUsuario, ex);
            throw ex;
        }
    }



}

