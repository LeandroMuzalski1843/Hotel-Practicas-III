package com.leandromuzalski.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/leandromuzalski/hotel/views/login" +
                "-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 450, 550);
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setTitle("Login de Usuario");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
