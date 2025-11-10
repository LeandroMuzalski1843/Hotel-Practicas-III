package com.leandromuzalski.hotel.controllers.usuario;

import com.leandromuzalski.hotel.DAO.UsuarioDAO;
import com.leandromuzalski.hotel.models.Usuario;
import com.leandromuzalski.hotel.util.Alerta;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class EditarController {
    @FXML private TextField txtNombre;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbRol;
    @FXML private Label lblError;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private Usuario usuarioActual;

    @FXML
    public void initialize() {
        cmbRol.setItems(FXCollections.observableArrayList("Administrador", "Empleado"));
    }

    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
        if (usuario != null) {
            txtNombre.setText(usuario.getNombreUsuario());
            txtUsuario.setText(usuario.getNombreUsuario());
            cmbRol.setValue(usuario.getRol());
        }
    }

    @FXML
    public void guardarEdicion(ActionEvent event) {
        lblError.setText("");

        String nombreUsuario = txtUsuario.getText().trim();
        String nuevaPassword = txtPassword.getText().trim();
        String rol = cmbRol.getValue();

        if (nombreUsuario.isEmpty()) {
            lblError.setText("El nombre de usuario es obligatorio.");
            return;
        }

        if (rol == null || rol.isEmpty()) {
            lblError.setText("Debe seleccionar un rol válido.");
            return;
        }

        boolean actualizarPassword = false;
        if (!nuevaPassword.isEmpty()) {
            if (nuevaPassword.length() < 6) {
                lblError.setText("La contraseña debe tener al menos 6 caracteres.");
                return;
            }
            if (!nuevaPassword.matches(".*[A-Z].*") || !nuevaPassword.matches(".*[a-z].*") || !nuevaPassword.matches(".*\\d.*")) {
                lblError.setText("La contraseña debe incluir mayúsculas, minúsculas y números.");
                return;
            }
            actualizarPassword = true;
        }

        try {
            Usuario usuarioParaActualizar = new Usuario(
                    usuarioActual.getUsuarioId(),
                    nombreUsuario,
                    usuarioActual.getContrasenia(),
                    rol
            );

            String nuevaContraseniaParaDAO = actualizarPassword ? nuevaPassword : null;
            boolean actualizado = usuarioDAO.actualizarUsuario(usuarioParaActualizar, nuevaContraseniaParaDAO);

            if (actualizado) {
                Alerta.mostrarAlerta("Éxito", "Usuario actualizado correctamente.");
                cerrarVentana();
            } else {
                lblError.setText("No se pudo actualizar el usuario.");
            }

        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar usuario", e);
            lblError.setText("Error al actualizar el usuario.");
        }
    }

    @FXML
    public void cancelarEdicion(ActionEvent event) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}

