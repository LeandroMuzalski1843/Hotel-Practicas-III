package com.leandromuzalski.hotel.controllers.habitacion;

import com.leandromuzalski.hotel.DAO.HabitacionDAO;
import com.leandromuzalski.hotel.models.Habitacion;
import com.leandromuzalski.hotel.util.Alerta;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class EditarController {

    @FXML private TextField txtId;
    @FXML private TextField txtCapacidad;
    @FXML private TextField txtTipo;
    @FXML private TextField txtTipoCama;
    @FXML private TextArea txtCaracteristicas;
    @FXML private TextField txtPrecio;

    private Habitacion habitacionActual;
    private final HabitacionDAO habitacionDAO = new HabitacionDAO();

    public void setHabitacionActual(Habitacion habitacion) {
        this.habitacionActual = habitacion;
        cargarDatosHabitacion();
    }

    private void cargarDatosHabitacion() {
        if (habitacionActual != null) {
            txtId.setText(String.valueOf(habitacionActual.getHabitacionId()));
            txtCapacidad.setText(String.valueOf(habitacionActual.getCapacidad()));
            txtTipo.setText(habitacionActual.getTipo());
            txtTipoCama.setText(habitacionActual.getTipoCama());
            txtCaracteristicas.setText(habitacionActual.getCaracteristicas());
            txtPrecio.setText(String.valueOf(habitacionActual.getPrecio()));
        }
    }

    @FXML
    private void actualizarHabitacion(ActionEvent event) {
        try {
            // Validación básica
            if (txtCapacidad.getText().isEmpty() || txtTipo.getText().isEmpty() ||
                    txtTipoCama.getText().isEmpty() || txtCaracteristicas.getText().isEmpty() ||
                    txtPrecio.getText().isEmpty()) {
                Alerta.mostrarAlerta("Error", "Todos los campos deben estar completos.");
                return;
            }

            int capacidad = Integer.parseInt(txtCapacidad.getText());
            String tipo = txtTipo.getText();
            String tipoCama = txtTipoCama.getText();
            String caracteristicas = txtCaracteristicas.getText();
            double precio = Double.parseDouble(txtPrecio.getText());

            // ✅ Crear nuevo objeto Habitacion con los datos actualizados,
            // manteniendo el mismo id y estado original
            Habitacion habitacionEditada = new Habitacion(
                    habitacionActual.getHabitacionId(),
                    capacidad,
                    tipo,
                    tipoCama,
                    caracteristicas,
                    precio,
                    habitacionActual.getEstado() // no se edita el estado
            );

            boolean actualizado = habitacionDAO.actualizarHabitacion(habitacionEditada);

            if (actualizado) {
                Alerta.mostrarAlerta("Éxito", "La habitación se actualizó correctamente.");
                cerrarVentana();
            } else {
                Alerta.mostrarAlerta("Error", "No se pudo actualizar la habitación.");
            }

        } catch (NumberFormatException e) {
            Alerta.mostrarAlerta("Error", "Ingrese valores válidos en los campos numéricos.");
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar habitación", e);
            Alerta.mostrarAlerta("Error", "Ocurrió un problema al actualizar la habitación.");
        }
    }

    @FXML
    private void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtId.getScene().getWindow();
        stage.close();
    }
}

