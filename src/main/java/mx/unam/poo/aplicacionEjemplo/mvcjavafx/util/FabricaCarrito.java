package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.ServicioVenta;
import mx.unam.poo.aplicacionEjemplo.reglasNegocio.ItemVenta;

public final class FabricaCarrito {
    private static final int TAMANO_IMAGEN = 56;

    private FabricaCarrito() {
    }

    public static VBox crearItemCarrito(ItemVenta item, ServicioVenta servicioVenta, Runnable onActualizarLista) {
        VBox itemBox = new VBox();
        itemBox.getStyleClass().add("cart-item");

        HBox contentBox = new HBox();
        contentBox.getStyleClass().add("cart-item-content");
        contentBox.setAlignment(Pos.CENTER_LEFT);
        contentBox.setSpacing(12);

        ImageView imgMini = new ImageView();
        imgMini.setFitWidth(TAMANO_IMAGEN);
        imgMini.setFitHeight(TAMANO_IMAGEN);
        imgMini.setPreserveRatio(true);
        imgMini.setClip(new Rectangle(TAMANO_IMAGEN, TAMANO_IMAGEN) {{
            setArcWidth(12);
            setArcHeight(12);
        }});

        ProductoConImagen prod = (ProductoConImagen) item.getProducto();

        if (prod != null) {
            String urlImagen = prod.getUrlImagen();
            if (urlImagen != null && !urlImagen.isEmpty()) {
                ImageCache.getImagenAsincrono(urlImagen, new ImageCache.ImageListaCallback() {
                    @Override
                    public void onComplete(Image imagen) {
                        imgMini.setImage(imagen);
                    }

                    @Override
                    public void onError() {
                        imgMini.setImage(ImageCache.getPlaceholder());
                    }
                });
            } else {
                imgMini.setImage(ImageCache.getPlaceholder());
            }
        }

        VBox cantidadBadge = new VBox();
        cantidadBadge.getStyleClass().add("cart-quantity-badge");
        Label lblCant = new Label("x" + item.getCantidad());
        cantidadBadge.getChildren().add(lblCant);

        VBox infoBox = new VBox();
        infoBox.setSpacing(4);
        HBox.setHgrow(infoBox, Priority.ALWAYS);
        Label lblDesc = new Label(item.getProducto().getDescripcion());
        lblDesc.getStyleClass().add("cart-item-description");
        lblDesc.setWrapText(true);
        Label lblSubtotal = new Label(UtilidadFormato.formatearMoneda(item.calcularTotal()));
        lblSubtotal.getStyleClass().add("cart-item-subtotal");
        infoBox.getChildren().addAll(lblDesc, lblSubtotal);

        Button btnEliminar = new Button("\u2715");
        btnEliminar.getStyleClass().add("btn-delete");

        final ItemVenta itemRef = item;
        btnEliminar.setOnAction(event -> {
            if (ModalUtil.confirmarEliminarItemCarrito(item.getProducto().getDescripcion(), item.getCantidad())) {
                servicioVenta.eliminarItem(itemRef);
                if (onActualizarLista != null) {
                    onActualizarLista.run();
                }
            }
        });

        contentBox.getChildren().addAll(imgMini, cantidadBadge, infoBox, btnEliminar);
        itemBox.getChildren().add(contentBox);

        return itemBox;
    }
}
