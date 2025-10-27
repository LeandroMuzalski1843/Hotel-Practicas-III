package com.leandromuzalski.hotel.util;
import javafx.scene.control.Alert;
public class Alerta {
    public static void mostrarAlerta(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
