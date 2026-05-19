package mx.unam.poo.aplicacionEjemplo.mvcjavafx.service;

import java.util.List;

import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;
import mx.unam.poo.aplicacionEjemplo.reglasNegocio.ItemVenta;
import mx.unam.poo.aplicacionEjemplo.reglasNegocio.Venta;

public class ServicioVenta {

    private final SesionVenta sesionVenta;

    public ServicioVenta() {
        this.sesionVenta = SesionVenta.getInstancia();
    }

    public Venta getVentaActual() {
        return sesionVenta.getVentaActual();
    }

    public boolean isVentaActiva() {
        return sesionVenta.isVentaActiva();
    }

    public int getCantidadItems() {
        return sesionVenta.getCantidadItems();
    }

    public double getTotalVenta() {
        return sesionVenta.getTotalVenta();
    }

    public int obtenerCantidadEnCarrito(int codigoProducto) {
        return sesionVenta.obtenerCantidadDeProducto(codigoProducto);
    }

    public boolean iniciarVenta() {
        return sesionVenta.iniciarVenta();
    }

    public int getCodigoVenta() {
        return sesionVenta.getCodigoVenta();
    }

    public List<ItemVenta> getItems() {
        return sesionVenta.getItems();
    }

    public boolean eliminarItem(ItemVenta item) {
        return sesionVenta.eliminarItem(item);
    }

    public boolean agregarProducto(ProductoConImagen producto) {
        return sesionVenta.agregarProducto(producto, 1);
    }

    public boolean confirmarVenta() {
        return sesionVenta.confirmarVenta();
    }

    public boolean cancelarVenta() {
        return sesionVenta.cancelarVenta();
    }
}
