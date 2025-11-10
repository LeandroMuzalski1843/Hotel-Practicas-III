package com.leandromuzalski.hotel.controllers.habitacion;


import com.leandromuzalski.hotel.DAO.HabitacionDAO;
import com.leandromuzalski.hotel.models.Habitacion;
import com.leandromuzalski.hotel.util.Alerta;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.event.ActionEvent;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class AgregarController {

    @FXML
    private TextField txtCapacidad;

    @FXML
    private TextField txtTipo;

    @FXML
    private TextField txtTipoCama;

    @FXML
    private TextArea txtCaracteristicas;

    @FXML
    private TextField txtPrecio;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnCancelar;

    private final HabitacionDAO habitacionDAO = new HabitacionDAO();

    // === GUARDAR HABITACIÓN ===
    @FXML
    public void guardarHabitacion(ActionEvent event) {
        // Validar campos vacíos
        if (txtCapacidad.getText().isEmpty() || txtTipo.getText().isEmpty() ||
                txtTipoCama.getText().isEmpty() || txtPrecio.getText().isEmpty()) {
            mostrarAlerta("Campos incompletos", "Por favor, complete todos los campos obligatorios.");
            return;
        }

        // Validar formato de capacidad (entero)
        int capacidad;
        try {
            capacidad = Integer.parseInt(txtCapacidad.getText());
            if (capacidad <= 0) {
                mostrarAlerta("Dato inválido", "La capacidad debe ser un número mayor a 0.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Dato inválido", "Ingrese una capacidad numérica válida.");
            return;
        }

        // Validar formato de precio (decimal)
        double precio;
        try {
            precio = Double.parseDouble(txtPrecio.getText());
            if (precio <= 0) {
                mostrarAlerta("Dato inválido", "El precio debe ser mayor a 0.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Dato inválido", "Ingrese un precio válido (solo números).");
            return;
        }

        // Crear objeto habitación
        Habitacion nuevaHabitacion = new Habitacion(
                0, // ID autoincremental
                capacidad,
                txtTipo.getText(),
                txtTipoCama.getText(),
                txtCaracteristicas.getText(),
                precio,
                "Disponible" // ✅ Estado fijo por defecto
        );

        // Intentar guardar
        try {
            boolean exito = habitacionDAO.agregarHabitacion(nuevaHabitacion);
            if (exito) {
                mostrarAlertaInfo("Éxito", "La habitación fue agregada correctamente.");
                cerrarVentana();
            } else {
                mostrarAlerta("Error", "No se pudo agregar la habitación.");
            }
        } catch (SQLException e) {
            mostrarAlerta("Error SQL", "Ocurrió un error al guardar la habitación:\n" + e.getMessage());
        }
    }

    // === CANCELAR ===
    @FXML
    public void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    // === UTILIDADES ===
    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarAlertaInfo(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
