package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.util.Duration;

public class UtilidadAnimacion {

    public static Timeline deslizarEntrada(Node nodo, Duration duracion) {
        Timeline timeline = new Timeline();
        timeline.getKeyFrames().add(new KeyFrame(duracion,
                new KeyValue(nodo.translateXProperty(), 0, Interpolator.EASE_OUT)));
        return timeline;
    }

    public static Timeline deslizarSalida(Node nodo, Duration duracion, double posicionFinal, Runnable alTerminar) {
        Timeline timeline = new Timeline();
        timeline.getKeyFrames().add(new KeyFrame(duracion,
                new KeyValue(nodo.translateXProperty(), posicionFinal, Interpolator.EASE_IN)));
        if (alTerminar != null) {
            timeline.setOnFinished(event -> alTerminar.run());
        }
        return timeline;
    }

    public static void animarBotonAgregado(final Button boton) {
        boton.setText("Agregado");
        boton.getStyleClass().add("added");
        Timeline timeline = new Timeline();
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(800),
                new KeyValue(boton.textProperty(), "Agregar")));
        timeline.setOnFinished(e -> boton.getStyleClass().remove("added"));
        timeline.play();
    }

    public static Timeline accionRetrasada(Duration duracion, final Runnable accion) {
        Timeline timeline = new Timeline();
        timeline.getKeyFrames().add(new KeyFrame(duracion, event -> accion.run()));
        return timeline;
    }
}
