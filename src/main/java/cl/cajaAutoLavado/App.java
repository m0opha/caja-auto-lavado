package cl.cajaAutoLavado;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Parent view = FXMLLoader.load(
            App.class.getResource("/cl/cajaAutoLavado/main.fxml")
        );
        Scene scene = new Scene(view, 1100, 760);
        scene.getStylesheets().add(
            App.class.getResource("/cl/cajaAutoLavado/styles.css").toExternalForm()
        );
        stage.setScene(scene);
        stage.setTitle("Caja Auto Lavado");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}