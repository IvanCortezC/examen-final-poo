package com.duoc.cafeteria;

import com.duoc.cafeteria.database.ConexionDB;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;

public class BebidasApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        try {
            ConexionDB.inicializarBaseDeDatos();
        } catch (SQLException e) {
            System.err.println("No se pudo preparar la base de datos: " + e.getMessage());
        }

        FXMLLoader fxmlLoader = new FXMLLoader(BebidasApplication.class.getResource("bebidas-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1020, 740);
        scene.getStylesheets().add(BebidasApplication.class.getResource("styles.css").toExternalForm());

        try (InputStream icono = BebidasApplication.class.getResourceAsStream("icono.png")) {
            if (icono != null) {
                stage.getIcons().add(new Image(icono));
            }
        }

        stage.setTitle("Cafetería - Gestión de la carta de bebidas (Café, Té y Jugos naturales)");
        stage.setMinWidth(900);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }
}
