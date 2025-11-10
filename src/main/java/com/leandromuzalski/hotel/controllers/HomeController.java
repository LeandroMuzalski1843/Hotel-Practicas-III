package com.leandromuzalski.hotel.controllers;

import com.leandromuzalski.hotel.DAO.HomeDAO;
import com.leandromuzalski.hotel.util.LoggerUtil;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.sql.SQLException;
import java.util.Map;

public class HomeController {

    @FXML private ImageView imgLogo;
    @FXML private Label lblTotalClientes;
    @FXML private Label lblHabitacionesDisponibles;
    @FXML private Label lblReservasActivas;
    @FXML private BarChart<String, Number> chartOcupacion;

    private final HomeDAO homeDAO = new HomeDAO();

    @FXML
    public void initialize() {
        try {
            cargarLogo();
            cargarResumen();
            cargarGraficoOcupacion();
        } catch (Exception e) {
            LoggerUtil.error("Error al inicializar HomeController", e);
        }
    }

    private void cargarLogo() {
        try {
            Image logo = new Image(getClass().getResourceAsStream("/com/leandromuzalski/hotel/img/logo.png"));
            imgLogo.setImage(logo);
        } catch (Exception e) {
            LoggerUtil.warn("No se pudo cargar el logo del sistema.");
        }
    }

    private void cargarResumen() {
        try {
            int totalClientes = homeDAO.obtenerTotalClientes();
            int habitacionesDisponibles = homeDAO.obtenerHabitacionesDisponibles();
            int reservasActivas = homeDAO.obtenerReservasActivas();

            lblTotalClientes.setText(String.valueOf(totalClientes));
            lblHabitacionesDisponibles.setText(String.valueOf(habitacionesDisponibles));
            lblReservasActivas.setText(String.valueOf(reservasActivas));
        } catch (SQLException e) {
            LoggerUtil.error("Error al cargar los datos del resumen del Home", e);
        }
    }

    private void cargarGraficoOcupacion() {
        try {
            Map<String, Double> ocupacionPorMes = homeDAO.obtenerOcupacionPorMes();

            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName("Ocupación (%)");

            for (Map.Entry<String, Double> entry : ocupacionPorMes.entrySet()) {
                serie.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }

            chartOcupacion.getData().clear();
            chartOcupacion.getData().add(serie);
        } catch (SQLException e) {
            LoggerUtil.error("Error al cargar gráfico de ocupación", e);
        }
    }
}

