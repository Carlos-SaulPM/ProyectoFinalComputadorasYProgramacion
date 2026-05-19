package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import java.util.List;
import java.util.function.Consumer;

import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;

public class ProductGridManager {

    private static final int PROVISIONAL_CARD_LIMIT = 12;
    private static final int PROVISIONAL_CARD_WIDTH = 240;
    private static final int PROVISIONAL_CARD_HEIGHT = 300;

    private final GridPane gridProductos;
    private final Consumer<ProductoConImagen> onAgregarAlCarrito;
    private int columnasActivas = 4;
    private VBox[] tarjetasProvisionales;
    private ChangeListener<Scene> sceneChangeListener;
    private ChangeListener<Number> widthChangeListener;
    private List<ProductoConImagen> currentProductos;

    public ProductGridManager(GridPane grid, ScrollPane scroll, Consumer<ProductoConImagen> onAdd) {
        this.gridProductos = grid;
        this.onAgregarAlCarrito = onAdd;
        grid.setHgap(Configuracion.GRID_GAP);
        grid.setVgap(Configuracion.GRID_GAP);
        grid.setPadding(new Insets(0));
        grid.setAlignment(Pos.CENTER);
        configurarResponsive(scroll);
    }

    private void configurarResponsive(ScrollPane scrollProductos) {
        widthChangeListener = (o, ov, nv) -> {
            double ancho = nv.doubleValue();
            double gridWidth = ancho * Configuracion.ANCHO_GRID_PORCENTAJE;
            gridProductos.setMaxWidth(gridWidth);
            gridProductos.setPrefWidth(gridWidth);
            int nuevasColumnas;
            if (ancho < Configuracion.ANCHO_UMBRAL_UNO) {
                nuevasColumnas = 1;
            } else if (ancho < Configuracion.ANCHO_UMBRAL_DOS) {
                nuevasColumnas = 2;
            } else if (ancho < Configuracion.ANCHO_UMBRAL_TRES) {
                nuevasColumnas = 3;
            } else {
                nuevasColumnas = 4;
            }
            if (nuevasColumnas != columnasActivas) {
                columnasActivas = nuevasColumnas;
                if (currentProductos != null && !currentProductos.isEmpty()) {
                    actualizarGrid(currentProductos);
                }
            }
        };

        sceneChangeListener = (obs, oldVal, newScene) -> {
            if (oldVal != null && widthChangeListener != null) {
                oldVal.widthProperty().removeListener(widthChangeListener);
            }
            if (newScene == null) {
                return;
            }
            newScene.widthProperty().addListener(widthChangeListener);
        };

        scrollProductos.sceneProperty().addListener(sceneChangeListener);
    }

    public void actualizarGrid(List<ProductoConImagen> productos) {
        this.currentProductos = productos;
        gridProductos.getChildren().clear();

        for (int i = 0; i < productos.size(); i++) {
            ProductoConImagen p = productos.get(i);
            VBox tarjeta = ConstructorTarjetaProducto.crearTarjeta(p, event -> onAgregarAlCarrito.accept(p));

            int fila = i / columnasActivas;
            int columna = i % columnasActivas;
            gridProductos.add(tarjeta, columna, fila);
        }
    }

    public void crearTarjetasProvisionales(List<ProductoConImagen> productos) {
        int numProductos = Math.min(productos.size(), PROVISIONAL_CARD_LIMIT);
        tarjetasProvisionales = new VBox[numProductos];

        for (int i = 0; i < numProductos; i++) {
            ProductoConImagen p = productos.get(i);
            VBox provisional = ConstructorTarjetaProducto.crearTarjeta(p, null);

            GridPane temporal = new GridPane();
            temporal.getChildren().add(provisional);

            provisional.setMinWidth(PROVISIONAL_CARD_WIDTH);
            provisional.setMinHeight(PROVISIONAL_CARD_HEIGHT);

            tarjetasProvisionales[i] = provisional;
        }
    }

    public void limpiarTarjetasProvisionales() {
        if (tarjetasProvisionales != null) {
            for (VBox v : tarjetasProvisionales) {
                VBox parent = (VBox) v.getParent();
                if (parent != null) {
                    parent.getChildren().remove(v);
                }
            }
            tarjetasProvisionales = null;
        }
    }
}
