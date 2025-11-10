package com.leandromuzalski.hotel.controllers.clientes;

import com.leandromuzalski.hotel.DAO.ClienteDAO;
import com.leandromuzalski.hotel.models.Cliente;
import com.leandromuzalski.hotel.util.Alerta;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class EditarController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private Label lblError;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private Cliente clienteActual;

    public void setClienteActual(Cliente cliente) {
        this.clienteActual = cliente;
        if (cliente != null) {
            txtNombre.setText(cliente.getNombre());
            txtCorreo.setText(cliente.getCorreo());
            txtTelefono.setText(cliente.getTelefono());
        }
    }

    @FXML
    private void guardarCambios(ActionEvent event) {
        lblError.setText("");

        String nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim();
        String telefono = txtTelefono.getText().trim();

        if (nombre.isEmpty() || correo.isEmpty() || telefono.isEmpty()) {
            lblError.setText("Todos los campos son obligatorios.");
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
            boolean actualizado = clienteDAO.actualizarCliente(clienteActual.getClienteId(), nombre, correo, telefono);

            if (actualizado) {
                Alerta.mostrarAlerta("Éxito", "Cliente actualizado correctamente.");
                cerrarVentana();
            } else {
                lblError.setText("No se pudo actualizar el cliente.");
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar cliente", e);
            lblError.setText("Error al actualizar el cliente.");
        }
    }

    @FXML
    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}
