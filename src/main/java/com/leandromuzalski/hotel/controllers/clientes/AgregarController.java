package com.leandromuzalski.hotel.controllers.clientes;

import com.leandromuzalski.hotel.DAO.ClienteDAO;
import com.leandromuzalski.hotel.util.Alerta;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class AgregarController {
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private Label lblError;

    private final ClienteDAO clienteDAO = new ClienteDAO();

    @FXML
    public void guardarCliente(ActionEvent event) {
        lblError.setText("");
        String nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim();
        String telefono = txtTelefono.getText().trim();

        // Validaciones
        if (nombre.isEmpty() || correo.isEmpty() || telefono.isEmpty()) {
            lblError.setText("Complete todos los campos.");
            return;
        }

        if (nombre.length() < 3) {
            lblError.setText("El nombre debe tener al menos 3 caracteres.");
            return;
        }

        if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            lblError.setText("El nombre solo puede contener letras.");
            return;
        }

        if (!correo.matches("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$")) {
            lblError.setText("Ingrese un correo electrónico válido.");
            return;
        }

        if (!telefono.matches("\\d{7,15}")) {
            lblError.setText("El teléfono debe contener entre 7 y 15 dígitos.");
            return;
        }

        try {
            boolean exito = clienteDAO.registrarCliente(nombre, correo, telefono);
            if (exito) {
                LoggerUtil.info("Cliente agregado: " + nombre);
                Alerta.mostrarAlerta("Éxito", "Cliente agregado correctamente.");
                cerrarVentana();
            } else {
                lblError.setText("No se pudo agregar el cliente.");
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error al agregar cliente", e);
            lblError.setText("Error al guardar cliente.");
        }
    }

    @FXML
    public void cerrarVentana(ActionEvent event) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}

