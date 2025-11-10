package com.leandromuzalski.hotel.controllers.usuario;

import com.leandromuzalski.hotel.DAO.UsuarioDAO;
import com.leandromuzalski.hotel.util.Alerta;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class AgregarController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbRol;
    @FXML private Label lblError;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    public void initialize() {
        cmbRol.setItems(FXCollections.observableArrayList("Administrador", "Empleado"));
    }

    @FXML
    public void guardarAgregar(ActionEvent event) {
        lblError.setText("");
        String nombre = txtNombre.getText().trim();
        String usuario = txtUsuario.getText().trim();
        String password = txtPassword.getText().trim();
        String rol = cmbRol.getValue();

        if (nombre.isEmpty() || usuario.isEmpty() || password.isEmpty() || rol == null) {
            lblError.setText("Complete todos los campos.");
            return;
        }

        if (usuario.length() < 3) {
            lblError.setText("El usuario debe tener al menos 3 caracteres.");
            return;
        }

        if (password.length() < 6) {
            lblError.setText("La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        if (!password.matches(".*[A-Z].*") || !password.matches(".*[a-z].*") || !password.matches(".*\\d.*")) {
            lblError.setText("La contraseña debe incluir mayúsculas, minúsculas y números.");
            return;
        }

        try {
            boolean exito = usuarioDAO.registrarUsuario(usuario, password, rol);
            if (exito) {
                LoggerUtil.info("Usuario agregado: " + usuario);
                Alerta.mostrarAlerta("Éxito", "Usuario agregado correctamente.");
                cerrarVentana();
            } else {
                lblError.setText("No se pudo agregar el usuario.");
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error al agregar usuario", e);
            lblError.setText("Error al guardar usuario.");
        }
    }

    @FXML
    public void cancelarAgregar(ActionEvent event) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }


}


