package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;

public class ConstructorTarjetaProducto {

    public static VBox crearTarjeta(final ProductoConImagen producto, final EventHandler<ActionEvent> onAgregar) {
        VBox tarjeta = new VBox();
        tarjeta.getStyleClass().add("product-card");
        tarjeta.setPrefWidth(240);
        tarjeta.setMinWidth(200);
        tarjeta.setMaxWidth(280);
        tarjeta.setMinHeight(340);
        tarjeta.setSpacing(12);

        VBox contenedorImagen = new VBox();
        contenedorImagen.getStyleClass().add("product-image-container");
        contenedorImagen.setPrefHeight(180);
        contenedorImagen.setMinHeight(180);
        contenedorImagen.setAlignment(Pos.CENTER);

        javafx.scene.image.Image placeholder = ImageCache.getPlaceholder();
        ImageView placeholderView = new ImageView(placeholder);
        placeholderView.setPreserveRatio(true);
        placeholderView.setFitWidth(140);
        placeholderView.setFitHeight(140);
        contenedorImagen.getChildren().add(placeholderView);

        ImageView imgView = new ImageView();
        imgView.setFitWidth(140);
        imgView.setFitHeight(140);
        imgView.setPreserveRatio(true);

        String urlImagen = (producto != null) ? producto.getUrlImagen() : null;
        if (urlImagen != null && !urlImagen.isEmpty()) {
            ImageCache.getImagenAsincrono(urlImagen, new ImageCache.ImageListaCallback() {
                @Override
                public void onComplete(Image imagen) {
                    contenedorImagen.getChildren().remove(placeholderView);
                    imgView.setImage(imagen);
                    contenedorImagen.getChildren().add(imgView);
                }

                @Override
                public void onError() {
                }
            });
        }

        Label lblDesc = new Label(producto.getDescripcion());
        lblDesc.setWrapText(true);
        lblDesc.setMinHeight(40);

        Label lblPrecio = new Label("$" + String.format("%.2f", producto.getPrecio()));
        lblPrecio.getStyleClass().add("product-price");

        int stock = producto.getCantidadStock();
        Label lblStock;
        final Button btnAgregar;

        if (stock > 0) {
            lblStock = new Label(stock + " pzs disponibles");
            lblStock.setStyle("-fx-text-fill: -fx-slate-500; -fx-font-size: 12px;");

            btnAgregar = new Button("Agregar");
            btnAgregar.getStyleClass().add("btn-add");

            btnAgregar.setOnAction(event -> {
                if (onAgregar != null) {
                    onAgregar.handle(event);
                }
                UtilidadAnimacion.animarBotonAgregado(btnAgregar);
            });
        } else {
            lblStock = new Label("Sin stock");
            lblStock.setStyle("-fx-text-fill: -fx-rose-500; -fx-font-weight: bold; -fx-font-size: 12px;");

            btnAgregar = new Button("Sin existencias");
            btnAgregar.getStyleClass().add("btn-add");
            btnAgregar.setDisable(true);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        tarjeta.getChildren().addAll(contenedorImagen, lblDesc, lblStock, spacer, lblPrecio, btnAgregar);

        return tarjeta;
    }
}
