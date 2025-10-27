package com.leandromuzalski.hotel.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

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
        cargarVista("/com/leandromuzalski/hotel/views/clientes.fxml");
    }

    @FXML
    private void handleUsuarios(ActionEvent event) {
        cargarVista("/com/leandromuzalski/hotel/views/usuarios.fxml");
    }

    @FXML
    private void handleReservas(ActionEvent event) {
        cargarVista("/com/leandromuzalski/hotel/views/reserva.fxml");
    }

    @FXML
    private void handleHabitaciones(ActionEvent event) {
        cargarVista("/com/leandromuzalski/hotel/views/habitacion.fxml");
    }

    @FXML
    private void cerrarSesion(ActionEvent event) {
        // En el futuro podrías redirigir al login en lugar de cerrar la app
        System.exit(0);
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
