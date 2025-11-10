module com.leandromuzalski.hotel {
    requires javafx.controls;
    requires javafx.fxml;
    requires jbcrypt;
    requires java.desktop;
    requires org.apache.logging.log4j;
    requires java.sql;


    opens com.leandromuzalski.hotel to javafx.fxml;
    exports com.leandromuzalski.hotel;

    opens com.leandromuzalski.hotel.util to javafx.fxml;
    exports com.leandromuzalski.hotel.util;

    opens com.leandromuzalski.hotel.models to javafx.fxml;
    exports com.leandromuzalski.hotel.models;

    opens com.leandromuzalski.hotel.controllers to javafx.fxml;
    exports com.leandromuzalski.hotel.controllers;

    opens com.leandromuzalski.hotel.controllers.usuario to javafx.fxml;
    exports com.leandromuzalski.hotel.controllers.usuario;

    opens com.leandromuzalski.hotel.controllers.clientes to javafx.fxml;
    exports com.leandromuzalski.hotel.controllers.clientes;

    opens com.leandromuzalski.hotel.controllers.habitacion to javafx.fxml;
    exports com.leandromuzalski.hotel.controllers.habitacion;

    opens com.leandromuzalski.hotel.DAO to javafx.fxml;
    exports com.leandromuzalski.hotel.DAO;

    exports com.leandromuzalski.hotel.controllers.reserva;
    opens com.leandromuzalski.hotel.controllers.reserva to javafx.fxml;


}