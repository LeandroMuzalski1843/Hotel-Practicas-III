package com.leandromuzalski.hotel.DAO;

import com.leandromuzalski.hotel.models.Usuario;
import com.leandromuzalski.hotel.util.DataBaseConnection;
import com.leandromuzalski.hotel.util.LoggerUtil;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    public boolean registrarUsuario(String nombre, String password,String rol) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, password, rol) VALUES (?, ?, ?)";

        // Encriptar la contraseña
        String hashedPass = BCrypt.hashpw(password, BCrypt.gensalt());

        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nombre);
            stmt.setString(2, hashedPass);
            stmt.setString(3, rol); // Rol por defecto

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
            throw ex; // se relanza para manejarlo en el controlador
        }
    }

    public Usuario obtenerUsuario(String nombre) {
        // Consulta actualizada: también obtenemos el rol
        String consulta = "SELECT id, password, rol FROM usuarios WHERE nombre = ? LIMIT 1";

        try (Connection conn = DataBaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(consulta);
            stmt.setString(1, nombre);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String passwordEncriptada = rs.getString("password");
                String rol = rs.getString("rol"); // Nuevo campo leído

                // Retornamos el usuario con todos los atributos
                return new Usuario(id, nombre, passwordEncriptada, rol);
            }
        } catch (SQLException ex) {
            LoggerUtil.error("Error al obtener usuario desde la base de datos.", ex);
        }

        // Si no se encuentra el usuario, retornamos null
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


}

