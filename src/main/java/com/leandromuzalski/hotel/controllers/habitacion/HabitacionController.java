package com.leandromuzalski.hotel.controllers.habitacion;

import com.leandromuzalski.hotel.DAO.HabitacionDAO;
import com.leandromuzalski.hotel.models.Habitacion;
import com.leandromuzalski.hotel.util.Alerta;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class HabitacionController {

    @FXML private TableView<Habitacion> tablaHabitaciones;
    @FXML private TableColumn<Habitacion, Integer> colId;
    @FXML private TableColumn<Habitacion, Integer> colCapacidad;
    @FXML private TableColumn<Habitacion, String> colTipo;
    @FXML private TableColumn<Habitacion, Double> colPrecio;
    @FXML private TableColumn<Habitacion, String> colEstado;

    private final HabitacionDAO habitacionDAO = new HabitacionDAO();
    private ObservableList<Habitacion> listaHabitaciones = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (tablaHabitaciones != null) {
            colId.setCellValueFactory(data -> data.getValue().habitacionIdProperty().asObject());
            colCapacidad.setCellValueFactory(data -> data.getValue().capacidadProperty().asObject());
            colTipo.setCellValueFactory(data -> data.getValue().tipoProperty());
            colPrecio.setCellValueFactory(data -> data.getValue().precioProperty().asObject());
            colEstado.setCellValueFactory(data -> data.getValue().estadoProperty());
            cargarHabitaciones();
        }
    }

    private void cargarHabitaciones() {
        try {
            listaHabitaciones = habitacionDAO.obtenerHabitaciones();
            tablaHabitaciones.setItems(listaHabitaciones);
        } catch (SQLException e) {
            LoggerUtil.error("Error al cargar habitaciones", e);
            Alerta.mostrarAlerta("Error", "No se pudieron cargar las habitaciones.");
        }
    }

    @FXML
    public void agregarHabitacion(ActionEvent event) {
        abrirVentanaModal("/com/leandromuzalski/hotel/views/habitacion/agregar.fxml");
        cargarHabitaciones();
    }

    @FXML
    public void editarHabitacion(ActionEvent event) {
        Habitacion seleccionada = tablaHabitaciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            Alerta.mostrarAlerta("Advertencia", "Debe seleccionar una habitación para editar.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/leandromuzalski/hotel/views/habitacion/editar.fxml")
            );
            Parent root = loader.load();

            // ✅ Usar el controlador correcto (EditarController)
            EditarController controller = loader.getController();
            controller.setHabitacionActual(seleccionada);

            Stage stage = new Stage(StageStyle.UNDECORATED);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.centerOnScreen();
            stage.showAndWait();

            // ✅ Refrescar lista al cerrar ventana
            cargarHabitaciones();

        } catch (IOException e) {
            LoggerUtil.error("Error al abrir ventana de edición", e);
            Alerta.mostrarAlerta("Error", "No se pudo abrir la ventana de edición.");
        }
    }

    @FXML
    private void eliminarHabitacion(ActionEvent event) {
        Habitacion seleccionada = tablaHabitaciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            Alerta.mostrarAlerta("Atención", "Debe seleccionar una habitación para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Está seguro que desea eliminar la habitación ID '" +
                seleccionada.getHabitacionId() + "'?");
        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean eliminado = habitacionDAO.eliminarHabitacion(seleccionada.getHabitacionId());
                if (eliminado) {
                    Alerta.mostrarAlerta("Éxito", "Habitación eliminada correctamente.");
                    cargarHabitaciones();
                } else {
                    Alerta.mostrarAlerta("Error", "No se encontró la habitación para eliminar.");
                }
            } catch (SQLException e) {
                LoggerUtil.error("Error al eliminar habitación", e);
                Alerta.mostrarAlerta("Error", "Ocurrió un error al eliminar la habitación.");
            }
        }
    }

    @FXML
    private void verInformacion(ActionEvent event) {
        Habitacion seleccionada = tablaHabitaciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            Alerta.mostrarAlerta("Atención", "Debe seleccionar una habitación para ver la información.");
            return;
        }

        StringBuilder info = new StringBuilder();
        info.append("ID: ").append(seleccionada.getHabitacionId()).append("\n")
                .append("Capacidad: ").append(seleccionada.getCapacidad()).append("\n")
                .append("Tipo: ").append(seleccionada.getTipo()).append("\n")
                .append("Tipo de Cama: ").append(seleccionada.getTipoCama()).append("\n")
                .append("Características: ").append(seleccionada.getCaracteristicas()).append("\n")
                .append("Precio: $").append(String.format("%.2f", seleccionada.getPrecio())).append("\n")
                .append("Estado: ").append(seleccionada.getEstado());

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información de la Habitación");
        alert.setHeaderText("Detalles de la habitación seleccionada");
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
}

