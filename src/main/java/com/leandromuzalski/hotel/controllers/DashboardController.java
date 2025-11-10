package com.leandromuzalski.hotel.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class DashboardController {

    @FXML
    private StackPane contenidoPrincipal;

    /**
     * Inicialización sin vista por defecto.
     * Deja el contenedor vacío hasta que el usuario seleccione una opción.
     */
    @FXML
    public void initialize() {
        cargarVista("/com/leandromuzalski/hotel/views/home.fxml");
    }

    @FXML
    private void handleHome(ActionEvent event) {
        cargarVista("/com/leandromuzalski/hotel/views/home.fxml");
    }

    @FXML
    private void handleClientes(ActionEvent event) {
        cargarVista("/com/leandromuzalski/hotel/views/clientes/clientes.fxml");
    }

    @FXML
    private void handleUsuarios(ActionEvent event) {
        cargarVista("/com/leandromuzalski/hotel/views/usuario/usuarios.fxml");
    }

    @FXML
    private void handleReservas(ActionEvent event) {
        cargarVista("/com/leandromuzalski/hotel/views/reserva/reserva.fxml");
    }

    @FXML
    private void handleHabitaciones(ActionEvent event) {
        cargarVista("/com/leandromuzalski/hotel/views/habitacion/habitacion.fxml");
    }

    @FXML
    private void cerrarSesion(ActionEvent event) {
        try {
            // Cargar la vista del login
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/leandromuzalski/hotel/views/login" +"-view" +
                    ".fxml"));
            Parent loginRoot = loader.load();

            // Crear una nueva ventana (Stage) para el login
            Stage loginStage = new Stage();
            loginStage.setScene(new Scene(loginRoot));
            loginStage.setTitle("Iniciar sesión");
            loginStage.centerOnScreen();
            loginStage.show();

            // Cerrar la ventana actual (Dashboard)
            Stage actualStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            actualStage.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Carga una vista FXML dentro del contenedor principal del dashboard.
     *
     * @param rutaFXML Ruta del archivo FXML a cargar.
     */
    private void cargarVista(String rutaFXML) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFXML));
            Node vista = loader.load();

            contenidoPrincipal.getChildren().clear();
            contenidoPrincipal.getChildren().add(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
