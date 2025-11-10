package com.leandromuzalski.hotel.controllers.reserva;

import com.leandromuzalski.hotel.DAO.ClienteDAO;
import com.leandromuzalski.hotel.DAO.HabitacionDAO;
import com.leandromuzalski.hotel.DAO.ReservaDAO;
import com.leandromuzalski.hotel.models.Cliente;
import com.leandromuzalski.hotel.models.Habitacion;
import com.leandromuzalski.hotel.models.Reserva;
import com.leandromuzalski.hotel.util.Alerta;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AgregarController {

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<Habitacion> cmbHabitacion;
    @FXML private DatePicker fechaEntrada;
    @FXML private DatePicker fechaSalida;
    @FXML private TextField txtAbono;
    @FXML private Label lblTotal;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final HabitacionDAO habitacionDAO = new HabitacionDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();

    @FXML
    public void initialize() {
        cargarClientes();
        cargarHabitaciones();

        // ✅ Bloquear fechas pasadas en los DatePicker
        fechaEntrada.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        fechaSalida.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        // Recalcular total automáticamente al cambiar fechas o habitación
        fechaEntrada.valueProperty().addListener((obs, oldVal, newVal) -> calcularTotal());
        fechaSalida.valueProperty().addListener((obs, oldVal, newVal) -> calcularTotal());
        cmbHabitacion.valueProperty().addListener((obs, oldVal, newVal) -> calcularTotal());
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteDAO.obtenerClientes();
            cmbCliente.getItems().setAll(clientes);
        } catch (SQLException e) {
            Alerta.mostrarAlerta("Error al cargar clientes", e.getMessage());
        }
    }

    private void cargarHabitaciones() {
        try {
            List<Habitacion> habitaciones = habitacionDAO.obtenerHabitaciones();
            cmbHabitacion.getItems().setAll(habitaciones);
        } catch (SQLException e) {
            Alerta.mostrarAlerta("Error al cargar habitaciones", e.getMessage());
        }
    }

    private void calcularTotal() {
        if (fechaEntrada.getValue() != null && fechaSalida.getValue() != null && cmbHabitacion.getValue() != null) {
            LocalDate entrada = fechaEntrada.getValue();
            LocalDate salida = fechaSalida.getValue();

            if (salida.isAfter(entrada)) {
                long dias = salida.toEpochDay() - entrada.toEpochDay();
                double precio = cmbHabitacion.getValue().getPrecio();
                lblTotal.setText("$ " + String.format("%.2f", dias * precio));
            } else {
                lblTotal.setText("—");
            }
        } else {
            lblTotal.setText("—");
        }
    }

    @FXML
    public void guardarReserva(ActionEvent event) {
        try {
            if (cmbCliente.getValue() == null || cmbHabitacion.getValue() == null ||
                    fechaEntrada.getValue() == null || fechaSalida.getValue() == null ||
                    txtAbono.getText().isEmpty()) {

                Alerta.mostrarAlerta("Campos incompletos", "Complete todos los campos antes de continuar.");
                return;
            }

            LocalDate entrada = fechaEntrada.getValue();
            LocalDate salida = fechaSalida.getValue();
            LocalDate hoy = LocalDate.now();

            // ✅ Validar fechas no pasadas
            if (entrada.isBefore(hoy) || salida.isBefore(hoy)) {
                Alerta.mostrarAlerta("Fechas inválidas", "No se permiten fechas anteriores a hoy.");
                return;
            }

            if (!salida.isAfter(entrada)) {
                Alerta.mostrarAlerta("Fechas inválidas", "La fecha de salida debe ser posterior a la de entrada.");
                return;
            }

            Habitacion habitacionSeleccionada = cmbHabitacion.getValue();
            double precio = habitacionSeleccionada.getPrecio();
            long dias = salida.toEpochDay() - entrada.toEpochDay();
            double total = dias * precio;

            // ✅ Validar abono inicial
            double abono;
            try {
                abono = Double.parseDouble(txtAbono.getText());

                if (abono <= 0) {
                    Alerta.mostrarAlerta("Dato inválido", "El abono inicial debe ser mayor que 0.");
                    return;
                }

                if (abono > total) {
                    Alerta.mostrarAlerta("Dato inválido", "El abono inicial no puede ser mayor que el total (" + total + ").");
                    return;
                }

            } catch (NumberFormatException e) {
                Alerta.mostrarAlerta("Dato inválido", "Ingrese un número válido en el campo de abono.");
                return;
            }

            int idHabitacion = habitacionSeleccionada.getHabitacionId();

            // Verificar disponibilidad
            boolean disponible = reservaDAO.habitacionDisponible(idHabitacion, entrada, salida);

            if (!disponible) {
                Alerta.mostrarAlerta("Habitación ocupada",
                        "La habitación seleccionada ya está reservada en las fechas elegidas.\n" +
                                "Seleccione otro rango de fechas o habitación.");
                return;
            }

            // Crear reserva
            Reserva nueva = new Reserva(
                    0,
                    cmbCliente.getValue().getClienteId(),
                    idHabitacion,
                    entrada,
                    salida,
                    "Pendiente",
                    total,
                    abono
            );

            boolean exito = reservaDAO.agregarReserva(nueva);

            if (exito) {
                Alerta.mostrarAlerta("Éxito", "Reserva guardada correctamente.");
                cerrarVentana(event);
            } else {
                Alerta.mostrarAlerta("Error", "No se pudo guardar la reserva.");
            }

        } catch (SQLException e) {
            Alerta.mostrarAlerta("Error SQL", "Ocurrió un error: " + e.getMessage());
        }
    }

    @FXML
    public void cerrarReserva(ActionEvent event) {
        cerrarVentana(event);
    }

    // ✅ Cierra la ventana usando el ActionEvent (sin depender de btnCancelar)
    private void cerrarVentana(ActionEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
}
