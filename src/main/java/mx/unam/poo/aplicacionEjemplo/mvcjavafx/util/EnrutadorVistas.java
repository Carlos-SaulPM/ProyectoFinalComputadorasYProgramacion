package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class EnrutadorVistas {

    private static final String HOJA_ESTILOS = "/mx/unam/poo/aplicacionEjemplo/mvcjavafx/styles.css";

    public static void navegar(ActionEvent evento, Vista vista) {
        try {
            Stage escenario = (Stage) ((Node) evento.getSource()).getScene().getWindow();
            FXMLLoader cargador = new FXMLLoader(EnrutadorVistas.class.getResource(vista.getRuta()));
            Parent raiz = cargador.load();
            Scene escena = new Scene(raiz, escenario.getScene().getWidth(), escenario.getScene().getHeight());
            escena.getStylesheets().add(EnrutadorVistas.class.getResource(HOJA_ESTILOS).toExternalForm());
            escenario.setTitle(vista.getTitulo());
            escenario.setScene(escena);
        } catch (Exception e) {
            Logger.error("EnrutadorVistas", "Error al navegar a " + vista.getRuta(), e);
        }
    }
}
