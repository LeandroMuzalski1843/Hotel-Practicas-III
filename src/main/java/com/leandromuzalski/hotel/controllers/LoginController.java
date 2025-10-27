package com.leandromuzalski.hotel.controllers;


import com.leandromuzalski.hotel.DAO.UsuarioDAO;
import com.leandromuzalski.hotel.models.Usuario;
import com.leandromuzalski.hotel.util.Alerta;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;


public class LoginController {


    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void manejarBotonLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        // 1. Llama al método modificado que devuelve el Usuario
        Usuario usuarioLogueado = usuarioDAO.comprobarLogin(username, password);

        if (usuarioLogueado != null) {
            // Login exitoso
            Alerta.mostrarAlerta("Login exitoso", "Bienvenido, " + usuarioLogueado.getNombreUsuario() + "!");

            // 2. Muestra la ventana principal
            cargarVentanaPrincipal(usuarioLogueado.getUsuarioId());

        } else {
            // Login fallido
            Alerta.mostrarAlerta("Error de login", "Usuario o contrasenia incorrectos");
        }
    }

    /**
     * Carga la ventana principal (main-view.fxml) y cierra la ventana de login.
     * @param usuarioId El ID del usuario que inició sesión.
     */
    private void cargarVentanaPrincipal(int usuarioId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/leandromuzalski/hotel/views/dashboard" +"-view" +
                    ".fxml"));
            Parent root = loader.load();

            Stage mainStage = new Stage();
            mainStage.setTitle("Página Principal - Hotel");
            mainStage.initStyle(StageStyle.UNDECORATED);
            mainStage.setScene(new Scene(root));
            mainStage.show();

            Stage loginStage = (Stage) usernameField.getScene().getWindow();
            loginStage.close();

        } catch (IOException e) {
            e.printStackTrace();
            Alerta.mostrarAlerta("Error de carga", "No se pudo cargar la vista principal.");
        }
    }


    @FXML
    private void manejarLinkRegistro() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/leandromuzalski1843/sistema/registro-view" +
                    ".fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Registro de Usuario");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void manejarLinkRegistro(ActionEvent actionEvent) {
    }

    public void manejarBotonCancelar(ActionEvent actionEvent) {
        System.exit(0);
    }
}



