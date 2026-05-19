package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;

public final class ModalUtil {

    private ModalUtil() {
    }

    private static void configurarDialogo(Alert alerta) {
        DialogPane dp = alerta.getDialogPane();
        dp.getStylesheets().add(
            ModalUtil.class.getResource("/mx/unam/poo/aplicacionEjemplo/mvcjavafx/styles.css").toExternalForm()
        );
    }

    private static void estilizarBotonPrimario(Alert alerta, ButtonType botonPrimario) {
        Button boton = (Button) alerta.getDialogPane().lookupButton(botonPrimario);
        if (boton != null) {
            boton.getStyleClass().add("dialog-button-primary");
        }
    }

    private static void estilizarBotonPeligro(Alert alerta, ButtonType botonPeligro) {
        Button boton = (Button) alerta.getDialogPane().lookupButton(botonPeligro);
        if (boton != null) {
            boton.getStyleClass().add("dialog-button-danger");
        }
    }

    public static boolean confirmarNuevoProducto(ProductoConImagen producto) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        configurarDialogo(alerta);
        alerta.setTitle("Confirmar nuevo producto");
        alerta.setHeaderText("¿Desea registrar el siguiente producto?");

        VBox contenido = new VBox(8);
        contenido.getChildren().add(crearEtiqueta("Descripción: " + producto.getDescripcion()));
        contenido.getChildren().add(crearEtiqueta("Precio Venta: " + UtilidadFormato.formatearMoneda(producto.getPrecio())));
        contenido.getChildren().add(crearEtiqueta("Precio Compra: " + UtilidadFormato.formatearMoneda(producto.getPrecioCompra())));
        contenido.getChildren().add(crearEtiqueta("Stock: " + producto.getCantidadStock() + " unidades"));

        if (producto.getUrlImagen() != null && !producto.getUrlImagen().trim().isEmpty()) {
            contenido.getChildren().add(crearEtiqueta("URL Imagen: " + producto.getUrlImagen()));
        }

        DialogPane dialogPane = alerta.getDialogPane();
        dialogPane.setContent(contenido);

        ButtonType botonAceptar = new ButtonType("Aceptar");
        ButtonType botonCancelar = new ButtonType("Cancelar");
        alerta.getButtonTypes().setAll(botonAceptar, botonCancelar);
        estilizarBotonPrimario(alerta, botonAceptar);

        return alerta.showAndWait().orElse(botonCancelar) == botonAceptar;
    }

    public static boolean confirmarEditarProducto(ProductoConImagen producto) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        configurarDialogo(alerta);
        alerta.setTitle("Confirmar edición");
        alerta.setHeaderText("¿Desea guardar los cambios del producto #" + producto.getCodigo() + "?");

        VBox contenido = new VBox(8);
        contenido.getChildren().add(crearEtiqueta("Descripción: " + producto.getDescripcion()));
        contenido.getChildren().add(crearEtiqueta("Precio Venta: " + UtilidadFormato.formatearMoneda(producto.getPrecio())));
        contenido.getChildren().add(crearEtiqueta("Precio Compra: " + UtilidadFormato.formatearMoneda(producto.getPrecioCompra())));
        contenido.getChildren().add(crearEtiqueta("Stock: " + producto.getCantidadStock() + " unidades"));

        alerta.getDialogPane().setContent(contenido);

        ButtonType botonGuardar = new ButtonType("Guardar");
        ButtonType botonCancelar = new ButtonType("Cancelar");
        alerta.getButtonTypes().setAll(botonGuardar, botonCancelar);
        estilizarBotonPrimario(alerta, botonGuardar);

        return alerta.showAndWait().orElse(botonCancelar) == botonGuardar;
    }

    public static boolean confirmarEliminarProducto(ProductoConImagen producto) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        configurarDialogo(alerta);
        alerta.setTitle("Eliminar producto");
        alerta.setHeaderText("¿Está seguro de eliminar este producto?");

        VBox contenido = new VBox(8);
        contenido.getChildren().add(crearEtiqueta("Código: " + producto.getCodigo()));
        contenido.getChildren().add(crearEtiqueta("Descripción: " + producto.getDescripcion()));
        contenido.getChildren().add(crearEtiqueta("Precio: " + UtilidadFormato.formatearMoneda(producto.getPrecio())));
        contenido.getChildren().add(crearEtiqueta("Stock: " + producto.getCantidadStock() + " unidades"));

        alerta.getDialogPane().setContent(contenido);

        ButtonType botonEliminar = new ButtonType("Eliminar");
        ButtonType botonCancelar = new ButtonType("Cancelar");
        alerta.getButtonTypes().setAll(botonEliminar, botonCancelar);
        estilizarBotonPeligro(alerta, botonEliminar);

        return alerta.showAndWait().orElse(botonCancelar) == botonEliminar;
    }

    public static boolean confirmarVenta(double total, int numItems) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        configurarDialogo(alerta);
        alerta.setTitle("Confirmar venta");
        alerta.setHeaderText("¿Confirmar la venta?");

        VBox contenido = new VBox(8);
        contenido.getChildren().add(crearEtiqueta("Número de productos: " + numItems));
        contenido.getChildren().add(crearEtiqueta("Total a pagar: " + UtilidadFormato.formatearMoneda(total)));

        alerta.getDialogPane().setContent(contenido);

        ButtonType botonConfirmar = new ButtonType("Confirmar");
        ButtonType botonCancelar = new ButtonType("Cancelar");
        alerta.getButtonTypes().setAll(botonConfirmar, botonCancelar);
        estilizarBotonPrimario(alerta, botonConfirmar);

        return alerta.showAndWait().orElse(botonCancelar) == botonConfirmar;
    }

    public static boolean confirmarCancelarVenta() {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        configurarDialogo(alerta);
        alerta.setTitle("Cancelar venta");
        alerta.setHeaderText("¿Está seguro de cancelar la venta actual?");

        Label advertencia = new Label("Esta acción eliminará todos los productos del carrito.");
        advertencia.setStyle("-fx-text-fill: -fx-rose-500; -fx-font-weight: bold;");
        alerta.getDialogPane().setContent(advertencia);

        ButtonType botonCancelar = new ButtonType("Cancelar venta");
        ButtonType botonRegresar = new ButtonType("Regresar");
        alerta.getButtonTypes().setAll(botonCancelar, botonRegresar);
        estilizarBotonPeligro(alerta, botonCancelar);

        return alerta.showAndWait().orElse(botonRegresar) == botonCancelar;
    }

    public static boolean confirmarEliminarItemCarrito(String descripcion, int cantidad) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        configurarDialogo(alerta);
        alerta.setTitle("Eliminar del carrito");
        alerta.setHeaderText("¿Eliminar este producto del carrito?");

        Label contenido = new Label("Producto: " + descripcion + "\nCantidad: " + cantidad);
        alerta.getDialogPane().setContent(contenido);

        ButtonType botonEliminar = new ButtonType("Eliminar");
        ButtonType botonCancelar = new ButtonType("Cancelar");
        alerta.getButtonTypes().setAll(botonEliminar, botonCancelar);
        estilizarBotonPeligro(alerta, botonEliminar);

        return alerta.showAndWait().orElse(botonCancelar) == botonEliminar;
    }

    public static void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        configurarDialogo(alerta);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static void mostrarExito(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        configurarDialogo(alerta);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private static Label crearEtiqueta(String texto) {
        return new Label(texto);
    }
}