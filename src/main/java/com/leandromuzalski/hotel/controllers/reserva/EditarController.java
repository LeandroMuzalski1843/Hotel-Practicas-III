package com.leandromuzalski.hotel.controllers.reserva;

import com.leandromuzalski.hotel.DAO.ClienteDAO;
import com.leandromuzalski.hotel.DAO.HabitacionDAO;
import com.leandromuzalski.hotel.DAO.ReservaDAO;
import com.leandromuzalski.hotel.models.Cliente;
import com.leandromuzalski.hotel.models.Habitacion;
import com.leandromuzalski.hotel.models.Reserva;
import com.leandromuzalski.hotel.util.Alerta;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class EditarController {

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<Habitacion> cmbHabitacion;
    @FXML private DatePicker dpEntrada;
    @FXML private DatePicker dpSalida;
    @FXML private TextField txtAbonoInicial;
    @FXML private Label lblTotal;
    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final HabitacionDAO habitacionDAO = new HabitacionDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();
    private Reserva reservaActual;

    @FXML
    public void initialize() {
        try {
            cmbCliente.setItems(clienteDAO.obtenerClientes());
            // 🔹 Cargar TODAS las habitaciones, incluso las ocupadas
            cmbHabitacion.setItems(habitacionDAO.obtenerHabitaciones());
        } catch (SQLException e) {
            LoggerUtil.error("Error al cargar datos iniciales en editar reserva", e);
            lblError.setText("Error al cargar clientes o habitaciones.");
        }

        // Recalcular total cuando cambian fechas o habitación
        dpEntrada.valueProperty().addListener((obs, oldVal, newVal) -> calcularTotal());
        dpSalida.valueProperty().addListener((obs, oldVal, newVal) -> calcularTotal());
        cmbHabitacion.valueProperty().addListener((obs, oldVal, newVal) -> calcularTotal());
    }

    public void setReservaActual(Reserva reserva) {
        this.reservaActual = reserva;

        if (reserva != null) {
            try {
                // Selecciona cliente y habitación actuales
                for (Cliente c : clienteDAO.obtenerClientes()) {
                    if (c.getClienteId() == reserva.getClienteId()) {
                        cmbCliente.setValue(c);
                        break;
                    }
                }

                for (Habitacion h : habitacionDAO.obtenerHabitaciones()) {
                    if (h.getHabitacionId() == reserva.getHabitacionId()) {
                        cmbHabitacion.setValue(h);
                        break;
                    }
                }

            } catch (SQLException e) {
                LoggerUtil.error("Error al cargar cliente o habitación de la reserva", e);
            }

            dpEntrada.setValue(reserva.getFechaEntrada());
            dpSalida.setValue(reserva.getFechaSalida());
            txtAbonoInicial.setText(String.valueOf(reserva.getAbonoInicial()));
            lblTotal.setText(String.format("%.2f", reserva.getTotal()));

            // 🔒 Bloquear edición si está finalizada
            if ("Finalizada".equalsIgnoreCase(reserva.getEstado())) {
                lblError.setText("Esta reserva está finalizada y no puede modificarse.");
                deshabilitarCampos();
            }
        }
    }

    private void deshabilitarCampos() {
        cmbCliente.setDisable(true);
        cmbHabitacion.setDisable(true);
        dpEntrada.setDisable(true);
        dpSalida.setDisable(true);
        txtAbonoInicial.setDisable(true);
        btnGuardar.setDisable(true);
    }

    @FXML
    public void guardarCambios(ActionEvent event) {
        lblError.setText("");

        Cliente cliente = cmbCliente.getValue();
        Habitacion habitacion = cmbHabitacion.getValue();
        LocalDate entrada = dpEntrada.getValue();
        LocalDate salida = dpSalida.getValue();
        String abonoTexto = txtAbonoInicial.getText().trim();

        if (cliente == null || habitacion == null || entrada == null || salida == null) {
            lblError.setText("Todos los campos son obligatorios.");
            return;
        }

        if (!salida.isAfter(entrada)) {
            lblError.setText("La fecha de salida debe ser posterior a la de entrada.");
            return;
        }

        double abonoInicial;
        try {
            abonoInicial = abonoTexto.isEmpty() ? 0.0 : Double.parseDouble(abonoTexto);
            if (abonoInicial < 0) {
                lblError.setText("El abono inicial no puede ser negativo.");
                return;
            }
        } catch (NumberFormatException e) {
            lblError.setText("El abono inicial debe ser numérico.");
            return;
        }

        long dias = ChronoUnit.DAYS.between(entrada, salida);
        double total = habitacion.getPrecio() * dias;

        try {
            // 🔍 Verificar disponibilidad para las fechas (excluyendo esta reserva)
            boolean disponible = reservaDAO.habitacionDisponibleParaEditar(
                    habitacion.getHabitacionId(),
                    entrada,
                    salida,
                    reservaActual.getReservaId()
            );

            if (!disponible) {
                lblError.setText("La habitación no está disponible para las fechas seleccionadas.");
                return;
            }

            Reserva reservaActualizada = new Reserva(
                    reservaActual.getReservaId(),
                    cliente.getClienteId(),
                    habitacion.getHabitacionId(),
                    entrada,
                    salida,
                    reservaActual.getEstado(), // 🔒 Mantener estado actual
                    abonoInicial,
                    total
            );

            boolean actualizado = reservaDAO.actualizarReserva(reservaActualizada);

            if (actualizado) {
                Alerta.mostrarAlerta("Éxito", "Reserva actualizada correctamente.");
                cerrarVentana();
            } else {
                lblError.setText("No se pudo actualizar la reserva.");
            }

        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar reserva", e);
            lblError.setText("Error al actualizar la reserva.");
        }
    }

    private void calcularTotal() {
        if (dpEntrada.getValue() == null || dpSalida.getValue() == null || cmbHabitacion.getValue() == null)
            return;

        LocalDate entrada = dpEntrada.getValue();
        LocalDate salida = dpSalida.getValue();

        if (!salida.isAfter(entrada))
            return;

        long dias = ChronoUnit.DAYS.between(entrada, salida);
        double total = cmbHabitacion.getValue().getPrecio() * dias;
        lblTotal.setText(String.format("%.2f", total));
    }

    @FXML
    public void cerrarEdicion(ActionEvent event) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) dpEntrada.getScene().getWindow();
        stage.close();
    }
}
