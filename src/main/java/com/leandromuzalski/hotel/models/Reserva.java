package com.leandromuzalski.hotel.models;

import javafx.beans.property.*;
import java.time.LocalDate;


public class Reserva {
    private final IntegerProperty reservaId;
    private final IntegerProperty clienteId;
    private final IntegerProperty habitacionId;
    private final ObjectProperty<LocalDate> fechaEntrada;
    private final ObjectProperty<LocalDate> fechaSalida;
    private final DoubleProperty abonoInicial;
    private final DoubleProperty total;
    private final StringProperty estado;

    private String nombreCliente;
    private String nombreHabitacion;

    public Reserva(int reservaId,int clienteId, int habitacionId,LocalDate fechaEntrada, LocalDate fechaSalida,
                   String estado, double total,double abonoInicial) {
        this.reservaId = new SimpleIntegerProperty(reservaId);
        this.clienteId = new SimpleIntegerProperty(clienteId);
        this.habitacionId = new SimpleIntegerProperty(habitacionId);
        this.fechaEntrada = new SimpleObjectProperty<>(fechaEntrada);
        this.fechaSalida = new SimpleObjectProperty<>(fechaSalida);
        this.estado = new SimpleStringProperty(estado);
        this.total = new SimpleDoubleProperty(total);
        this.abonoInicial = new SimpleDoubleProperty(abonoInicial);
    }


    // Constructor nuevo (solo para uso del DAO)
    public Reserva(int reservaId, int clienteId, int habitacionId,
                   LocalDate fechaEntrada, LocalDate fechaSalida,
                   double abonoInicial, double total, String estado,
                   String nombreCliente, String nombreHabitacion) {
        this.reservaId = new SimpleIntegerProperty(reservaId);
        this.clienteId = new SimpleIntegerProperty(clienteId);
        this.habitacionId = new SimpleIntegerProperty(habitacionId);
        this.fechaEntrada = new SimpleObjectProperty<>(fechaEntrada);
        this.fechaSalida = new SimpleObjectProperty<>(fechaSalida);
        this.abonoInicial = new SimpleDoubleProperty(abonoInicial);
        this.total = new SimpleDoubleProperty(total);
        this.estado = new SimpleStringProperty(estado);
        this.nombreCliente = nombreCliente;
        this.nombreHabitacion = nombreHabitacion;
    }

    public String getNombreCliente() { return nombreCliente; }
    public String getNombreHabitacion() { return nombreHabitacion; }


    public int getReservaId() {
        return reservaId.get();
    }

    public IntegerProperty reservaIdProperty() {
        return reservaId;
    }

    public int getClienteId() {
        return clienteId.get();
    }

    public IntegerProperty clienteIdProperty() {
        return clienteId;
    }

    public int getHabitacionId() {
        return habitacionId.get();
    }

    public IntegerProperty habitacionIdProperty() {
        return habitacionId;
    }

    public LocalDate getFechaEntrada() {
        return fechaEntrada.get();
    }

    public ObjectProperty<LocalDate> fechaEntradaProperty() {
        return fechaEntrada;
    }

    public LocalDate getFechaSalida() {
        return fechaSalida.get();
    }

    public ObjectProperty<LocalDate> fechaSalidaProperty() {
        return fechaSalida;
    }

    public double getAbonoInicial() {
        return abonoInicial.get();
    }

    public DoubleProperty abonoInicialProperty() {
        return abonoInicial;
    }

    public double getTotal() {
        return total.get();
    }

    public DoubleProperty totalProperty() {
        return total;
    }

    public String getEstado() {
        return estado.get();
    }

    public StringProperty estadoProperty() {
        return estado;
    }

}
