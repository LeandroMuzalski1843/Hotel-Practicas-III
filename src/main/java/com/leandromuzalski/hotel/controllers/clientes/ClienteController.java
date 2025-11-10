package com.leandromuzalski.hotel.controllers.clientes;

import com.leandromuzalski.hotel.DAO.ClienteDAO;
import com.leandromuzalski.hotel.models.Cliente;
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
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class ClienteController {

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colCorreo;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colFrecuente; // 🔹 Cambiado a String

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (tablaClientes != null) {
            colId.setCellValueFactory(data -> data.getValue().clienteIdProperty().asObject());
            colNombre.setCellValueFactory(data -> data.getValue().nombreProperty());
            colCorreo.setCellValueFactory(data -> data.getValue().correoProperty());
            colTelefono.setCellValueFactory(data -> data.getValue().telefonoProperty());

            // 🔹 Mostramos “Frecuente” o “No frecuente”
            colFrecuente.setCellValueFactory(data -> {
                boolean esFrecuente = data.getValue().isFrecuente();
                String texto = esFrecuente ? "Frecuente" : "No frecuente";
                return new javafx.beans.property.SimpleStringProperty(texto);
            });

            cargarClientes();
        }
    }

    private void cargarClientes() {
        try {
            listaClientes = clienteDAO.obtenerClientes();
            tablaClientes.setItems(listaClientes);
        } catch (SQLException e) {
            LoggerUtil.error("Error al cargar clientes", e);
            Alerta.mostrarAlerta("Error", "No se pudieron cargar los clientes.");
        }
    }

    @FXML
    public void agregarCliente(ActionEvent event) {
        abrirVentanaModal("/com/leandromuzalski/hotel/views/clientes/agregar.fxml");
        cargarClientes();
    }

    @FXML
    public void editarCliente(ActionEvent event) {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            Alerta.mostrarAlerta("Advertencia", "Debe seleccionar un cliente para editar.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/leandromuzalski/hotel/views/clientes/editar.fxml"));
            Parent root = loader.load();

            EditarController controller = loader.getController();
            controller.setClienteActual(seleccionado);

            Stage stage = new Stage(StageStyle.UNDECORATED);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.centerOnScreen();
            stage.showAndWait();

            cargarClientes();
        } catch (IOException e) {
            LoggerUtil.error("Error al abrir ventana de edición de cliente", e);
            Alerta.mostrarAlerta("Error", "No se pudo abrir la ventana de edición.");
        }
    }

    @FXML
    private void eliminarCliente(ActionEvent event) {
        Cliente clienteSeleccionado = tablaClientes.getSelectionModel().getSelectedItem();

        if (clienteSeleccionado == null) {
            Alerta.mostrarAlerta("Atención", "Debe seleccionar un cliente para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Está seguro que desea eliminar a '" + clienteSeleccionado.getNombre() + "'?");
        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean eliminado = clienteDAO.eliminarCliente(clienteSeleccionado.getClienteId());
                if (eliminado) {
                    Alerta.mostrarAlerta("Éxito", "Cliente eliminado correctamente.");
                    cargarClientes();
                } else {
                    Alerta.mostrarAlerta("Error", "No se encontró el cliente para eliminar.");
                }
            } catch (SQLException e) {
                LoggerUtil.error("Error al eliminar cliente", e);
                Alerta.mostrarAlerta("Error", "Ocurrió un error al eliminar el cliente.");
            }
        }
    }

    // Utilidad para abrir modales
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
