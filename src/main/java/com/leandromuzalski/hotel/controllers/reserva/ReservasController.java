package com.leandromuzalski.hotel.controllers.reserva;

import com.leandromuzalski.hotel.DAO.ReservaDAO;
import com.leandromuzalski.hotel.models.Reserva;
import com.leandromuzalski.hotel.util.Alerta;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.sql.SQLException;

public class ReservasController {

    @FXML private TableView<Reserva> tablaReservas;
    @FXML private TableColumn<Reserva, Integer> colId;
    @FXML private TableColumn<Reserva, String> colCliente;
    @FXML private TableColumn<Reserva, String> colHabitacion;
    @FXML private TableColumn<Reserva, String> colEstado;

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private ObservableList<Reserva> listaReservas = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (tablaReservas != null) {
            /*
            colId.setCellValueFactory(data -> data.getValue().reservaIdProperty().asObject());
            colCliente.setCellValueFactory(data -> data.getValue().clienteIdProperty().asString());
            colHabitacion.setCellValueFactory(data -> data.getValue().habitacionIdProperty().asString());
            colEstado.setCellValueFactory(data -> data.getValue().estadoProperty());
            */
            colId.setCellValueFactory(new PropertyValueFactory<>("reservaId"));
            colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
            colHabitacion.setCellValueFactory(new PropertyValueFactory<>("nombreHabitacion"));
            colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

            try {
                // Libera automáticamente habitaciones con fecha de salida vencida
                reservaDAO.liberarHabitacionesVencidas();
            } catch (SQLException e) {
                LoggerUtil.error("Error al liberar habitaciones vencidas", e);
            }

            cargarReservas();
        }
    }

    private void cargarReservas() {
        try {
            listaReservas = FXCollections.observableArrayList(reservaDAO.obtenerReservas());
            tablaReservas.setItems(listaReservas);
        } catch (SQLException e) {
            LoggerUtil.error("Error al cargar reservas", e);
            Alerta.mostrarAlerta("Error", "No se pudieron cargar las reservas.");
        }
    }

    @FXML
    private void agregarReserva(ActionEvent event) {
        try {
            abrirVentanaModal("/com/leandromuzalski/hotel/views/reserva/agregar.fxml");
            cargarReservas();
        } catch (Exception e) {
            LoggerUtil.error("Error al abrir ventana de nueva reserva", e);
            Alerta.mostrarAlerta("Error", "No se pudo abrir la ventana de nueva reserva.");
        }
    }

    @FXML
    private void verInformacion(ActionEvent event) {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alerta.mostrarAlerta("Atención", "Debe seleccionar una reserva para ver la información.");
            return;
        }

        StringBuilder info = new StringBuilder();
        info.append("🧾 Información de la Reserva\n\n")
                .append("ID Reserva: ").append(seleccionada.getReservaId()).append("\n")
                .append("Cliente: ").append(seleccionada.getNombreCliente()).append("\n")
                .append("Habitación: ").append(seleccionada.getNombreHabitacion()).append("\n")
                .append("Fecha de entrada: ").append(seleccionada.getFechaEntrada()).append("\n")
                .append("Fecha de salida: ").append(seleccionada.getFechaSalida()).append("\n")
                .append("Estado: ").append(seleccionada.getEstado()).append("\n")
                .append("Abono inicial: $").append(seleccionada.getAbonoInicial()).append("\n")
                .append("Total: $").append(seleccionada.getTotal());

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información de la Reserva");
        alert.setHeaderText("Detalles de la reserva seleccionada");
        alert.setContentText(info.toString());
        alert.showAndWait();
    }

    private void abrirVentanaModal(String rutaFXML) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(rutaFXML));
            Stage stage = new Stage(StageStyle.UNDECORATED);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.centerOnScreen();
            stage.showAndWait();
        } catch (IOException e) {
            LoggerUtil.error("Error al abrir ventana modal", e);
            Alerta.mostrarAlerta("Error", "No se pudo abrir la ventana.");
        }
    }

    @FXML
    private void confirmarReserva(ActionEvent event) {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            Alerta.mostrarAlerta("Atención", "Debe seleccionar una reserva para confirmar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Reserva");
        confirmacion.setHeaderText("¿Desea confirmar esta reserva?");
        confirmacion.setContentText("ID Reserva: " + seleccionada.getReservaId());

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    boolean exito = reservaDAO.actualizarEstado(seleccionada.getReservaId(), "Confirmada");
                    if (exito) {
                        Alerta.mostrarAlerta("Éxito", "La reserva fue confirmada correctamente.");
                        cargarReservas();
                    }
                } catch (SQLException e) {
                    LoggerUtil.error("Error al confirmar reserva", e);
                    Alerta.mostrarAlerta("Error SQL", e.getMessage());
                }
            }
        });
    }

    @FXML
    public void cancelarReserva(ActionEvent event) {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            Alerta.mostrarAlerta("Atención", "Debe seleccionar una reserva para cancelar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Cancelar Reserva");
        confirmacion.setHeaderText("¿Está seguro de que desea cancelar y eliminar esta reserva?");
        confirmacion.setContentText("ID: " + seleccionada.getReservaId());

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    boolean exito = reservaDAO.eliminarReserva(seleccionada.getReservaId(), seleccionada.getHabitacionId());
                    if (exito) {
                        Alerta.mostrarAlerta("Éxito", "La reserva fue cancelada y eliminada correctamente.");
                        cargarReservas();
                    } else {
                        Alerta.mostrarAlerta("Error", "No se pudo eliminar la reserva.");
                    }
                } catch (SQLException e) {
                    LoggerUtil.error("Error al eliminar reserva", e);
                    Alerta.mostrarAlerta("Error SQL", e.getMessage());
                }
            }
        });
    }


    // ✅ Registrar salida del cliente y liberar habitación (forzada)
    @FXML
    public void salidaCliente(ActionEvent event) {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            Alerta.mostrarAlerta("Atención", "Debe seleccionar una reserva para registrar la salida.");
            return;
        }

        if (!"Confirmada".equalsIgnoreCase(seleccionada.getEstado())) {
            Alerta.mostrarAlerta("Atención", "Solo se pueden finalizar reservas confirmadas.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Salida del Cliente");
        confirmacion.setHeaderText("¿Desea finalizar esta reserva ahora?");
        confirmacion.setContentText("La habitación quedará disponible de inmediato.");

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    boolean exito = reservaDAO.finalizarReservaForzada(seleccionada.getReservaId(), seleccionada.getHabitacionId());
                    if (exito) {
                        Alerta.mostrarAlerta("Éxito", "La reserva fue finalizada y la habitación liberada correctamente.");
                        cargarReservas();
                    } else {
                        Alerta.mostrarAlerta("Error", "No se pudo finalizar la reserva.");
                    }
                } catch (SQLException e) {
                    LoggerUtil.error("Error al finalizar reserva", e);
                    Alerta.mostrarAlerta("Error SQL", e.getMessage());
                }
            }
        });
    }


    @FXML
    public void editarReserva(ActionEvent event) {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            Alerta.mostrarAlerta("Atención", "Debe seleccionar una reserva para editar.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/leandromuzalski/hotel/views/reserva/editar.fxml"));
            Parent root = loader.load();

            EditarController controlador = loader.getController();
            controlador.setReservaActual(seleccionada);

            Stage stage = new Stage(StageStyle.UNDECORATED);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.centerOnScreen();
            stage.showAndWait();

            cargarReservas();

        } catch (IOException e) {
            LoggerUtil.error("Error al abrir ventana de edición de reserva", e);
            Alerta.mostrarAlerta("Error", "No se pudo abrir la ventana de edición.");
        }
    }
}
