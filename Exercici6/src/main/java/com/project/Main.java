package com.project;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Clase principal de la aplicación JavaFX.
 * Se encarga de cargar la interfaz gráfica desde el archivo FXML y configurar la ventana.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Cargamos la vista principal definida en el archivo FXML
        Parent root = FXMLLoader.load(getClass().getResource("/assets/layout.fxml"));
        Scene scene = new Scene(root);

        // Configuramos la escena, el título y bloqueamos el redimensionamiento de la ventana
        stage.setScene(scene);
        stage.setTitle("Exemple Paint");
        stage.setResizable(false);

        // Si el sistema operativo no es Mac, añadimos un icono personalizado a la ventana
        if (!System.getProperty("os.name").contains("Mac")) {
            Image icon = new Image(getClass().getResourceAsStream("/icons/icon.png"));
            stage.getIcons().add(icon);
        }

        // Mostramos la ventana en pantalla
        stage.show();
    }

    public static void main(String[] args) {
        // Inicia el ciclo de vida de la aplicación JavaFX
        launch(args);
    }
}