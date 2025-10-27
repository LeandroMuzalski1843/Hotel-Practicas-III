package com.leandromuzalski.hotel;
import com.leandromuzalski.hotel.util.DataBaseConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class crearUsuarioPrueba {
    public static void main(String[] args) {
        String nombre = "admin";
        String password = "admin";
        String hashedPass = BCrypt.hashpw(password, BCrypt.gensalt());
        String consulta = "INSERT INTO usuarios (nombre, password) VALUES (?, ?) ";

        try (Connection conn = DataBaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(consulta);
            stmt.setString(1, nombre);
            stmt.setString(2, hashedPass);
            int filas = stmt.executeUpdate();
            System.out.println(filas > 0);
        } catch (SQLException ex) {
            System.out.println(ex);
        }
    }
}
