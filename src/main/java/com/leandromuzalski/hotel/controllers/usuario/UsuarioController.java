package com.leandromuzalski.hotel.controllers.usuario;


import com.leandromuzalski.hotel.DAO.UsuarioDAO;
import com.leandromuzalski.hotel.models.Usuario;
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

public class UsuarioController {

    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TableColumn<Usuario, Integer> colId;
    @FXML private TableColumn<Usuario, String> colNombreUsuario;
    @FXML private TableColumn<Usuario, String> colRol;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (tablaUsuarios != null) {
            colId.setCellValueFactory(data -> data.getValue().usuarioIdProperty().asObject());
            colNombreUsuario.setCellValueFactory(data -> data.getValue().nombreUsuarioProperty());
            colRol.setCellValueFactory(data -> data.getValue().rolProperty());
            cargarUsuarios();
        }
    }

    private void cargarUsuarios() {
        try {
            listaUsuarios = usuarioDAO.obtenerUsuarios();
            tablaUsuarios.setItems(listaUsuarios);
        } catch (SQLException e) {
            LoggerUtil.error("Error al cargar usuarios", e);
            Alerta.mostrarAlerta("Error", "No se pudieron cargar los usuarios.");
        }
    }

    @FXML
    public void agregarUsuario(ActionEvent event) {
        abrirVentanaModal("/com/leandromuzalski/hotel/views/usuario/agregar.fxml");
        cargarUsuarios();
    }

    @FXML
    public void editarUsuario(ActionEvent event) {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alerta.mostrarAlerta("Advertencia", "Debe seleccionar un usuario para editar.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/leandromuzalski/hotel/views/usuario/editar.fxml"));
            Parent root = loader.load();

            EditarController controller = loader.getController();
            controller.setUsuarioActual(seleccionado);

            Stage stage = new Stage(StageStyle.UNDECORATED);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.centerOnScreen();
            stage.showAndWait();

            cargarUsuarios();
        } catch (IOException e) {
            LoggerUtil.error("Error al abrir ventana de edición", e);
        }
    }
    @FXML
    private void eliminarUsuario(ActionEvent event) {
        Usuario usuarioSeleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();

        if (usuarioSeleccionado == null) {
            Alerta.mostrarAlerta("Atención", "Debe seleccionar un usuario para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Está seguro que desea eliminar al usuario '" + usuarioSeleccionado.getNombreUsuario() + "'?");
        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean eliminado = usuarioDAO.eliminarUsuario(usuarioSeleccionado.getUsuarioId());
                if (eliminado) {
                    Alerta.mostrarAlerta("Éxito", "Usuario eliminado correctamente.");
                    cargarUsuarios(); // refresca la tabla
                } else {
                    Alerta.mostrarAlerta("Error", "No se encontró el usuario para eliminar.");
                }
            } catch (SQLException e) {
                LoggerUtil.error("Error al eliminar usuario", e);
                Alerta.mostrarAlerta("Error", "Ocurrió un error al eliminar el usuario.");
            }
        }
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

