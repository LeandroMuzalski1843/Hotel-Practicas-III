package com.leandromuzalski.hotel.controllers;

import com.leandromuzalski.hotel.DAO.UsuarioDAO;
import com.leandromuzalski.hotel.util.Alerta;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegistroController {
    @FXML
    private TextField txtNombre;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Button btnAceptar;

    @FXML
    private Button btnCancelar;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    /*
    @FXML
    private void initialize() {
        btnAceptar.setOnAction(e -> manejarRegistro());
        btnCancelar.setOnAction(e -> limpiarCampos());
    }

    private void manejarRegistro() {
        String nombre = txtNombre.getText().trim();
        String password = txtPassword.getText().trim();

        if (nombre.isEmpty() || password.isEmpty()) {
            Alerta.mostrarAlerta("error","Debe ingresar nombre y contraseña");
            return;
        }
        if (password.length() < 8){
            Alerta.mostrarAlerta("error", "La contraseña debe ser de 8 o mas caracteres");

        }


        try {
            boolean creado = usuarioDAO.registrarUsuario(nombre, password);
            if (creado) {
                Alerta.mostrarAlerta("Exito","Usuario creado con exito");
                limpiarCampos();
            } else {
                Alerta.mostrarAlerta("Error","Nombre de usuario ocupado");
            }
        } catch (Exception ex) {
            LoggerUtil.error("Error al registrar usuario: "+ex.getMessage(),ex);
        }
    }
    */
    private void limpiarCampos() {
        txtNombre.clear();
        txtPassword.clear();
    }


    public void manejarAceptar(ActionEvent actionEvent) {
    }

    public void manejarCancelar(ActionEvent actionEvent) {
    }

    public void manejarLinkLogin(ActionEvent actionEvent) {
    }
}
