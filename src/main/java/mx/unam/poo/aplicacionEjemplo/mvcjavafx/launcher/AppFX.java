package mx.unam.poo.aplicacionEjemplo.mvcjavafx.launcher;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.util.Vista;

public class AppFX extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(Vista.ROLE_SELECTION.getRuta()));

        Parent root = loader.load();

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double w = bounds.getWidth() * 0.8;
        double h = w * 10.0 / 16.0;
        if (h > bounds.getHeight() * 0.8) {
            h = bounds.getHeight() * 0.8;
            w = h * 16.0 / 10.0;
        }

        Scene scene = new Scene(root, w, h);
        scene.getStylesheets().add(getClass().getResource("/mx/unam/poo/aplicacionEjemplo/mvcjavafx/styles.css").toExternalForm());

        stage.setTitle("Punto de Venta - Selección de Modo");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
