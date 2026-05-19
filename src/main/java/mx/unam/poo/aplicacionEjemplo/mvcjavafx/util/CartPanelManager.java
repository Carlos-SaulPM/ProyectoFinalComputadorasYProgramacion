package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import java.util.List;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.ServicioVenta;
import mx.unam.poo.aplicacionEjemplo.reglasNegocio.ItemVenta;

public class CartPanelManager {

    private final VBox panelCarrito;
    private final VBox listaCarrito;
    private final Label lblContadorCarrito;
    private final Label lblTotal;
    private final Button btnConfirmar;
    private final Button btnCancelar;
    private final ServicioVenta servicioVenta;

    public CartPanelManager(VBox panelCarrito, VBox listaCarrito, Label lblContadorCarrito,
                            Label lblTotal, Button btnConfirmar, Button btnCancelar,
                            ServicioVenta servicioVenta) {
        this.panelCarrito = panelCarrito;
        this.listaCarrito = listaCarrito;
        this.lblContadorCarrito = lblContadorCarrito;
        this.lblTotal = lblTotal;
        this.btnConfirmar = btnConfirmar;
        this.btnCancelar = btnCancelar;
        this.servicioVenta = servicioVenta;
    }

    public void mostrar() {
        panelCarrito.setVisible(true);
        UtilidadAnimacion.deslizarEntrada(panelCarrito, Duration.millis(Configuracion.ANIMACION_CARRITO_DURACION_MS)).play();
        actualizarLista();
    }

    public void ocultar() {
        UtilidadAnimacion.deslizarSalida(panelCarrito,
                Duration.millis(Configuracion.ANIMACION_CARRITO_DURACION_MS),
                Configuracion.PANEL_CARRITO_TRANSLATE_X,
                () -> panelCarrito.setVisible(false)).play();
    }

    public void actualizarLista() {
        listaCarrito.getChildren().clear();

        if (!servicioVenta.isVentaActiva()) {
            return;
        }

        List<ItemVenta> items = servicioVenta.getItems();

        for (ItemVenta item : items) {
            VBox itemBox = FabricaCarrito.crearItemCarrito(item, servicioVenta, this::actualizarLista);
            listaCarrito.getChildren().add(itemBox);
        }

        lblTotal.setText("Total: " + UtilidadFormato.formatearMoneda(servicioVenta.getTotalVenta()));
    }

    public void actualizarContador() {
        lblContadorCarrito.setText(String.valueOf(servicioVenta.getCantidadItems()));
    }

    public void actualizarControles(boolean habilitados) {
        btnConfirmar.setDisable(!habilitados);
        btnCancelar.setDisable(!habilitados);
    }

    public void limpiarVistaCarrito() {
        actualizarControles(false);
        actualizarContador();
        lblTotal.setText("Total: $0.00");
        listaCarrito.getChildren().clear();
    }
}
