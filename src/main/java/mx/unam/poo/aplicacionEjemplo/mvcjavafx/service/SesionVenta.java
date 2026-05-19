package mx.unam.poo.aplicacionEjemplo.mvcjavafx.service;

import java.util.Collections;
import java.util.List;

import mx.unam.poo.aplicacionEjemplo.reglasNegocio.CatalogoVentas;
import mx.unam.poo.aplicacionEjemplo.reglasNegocio.ItemVenta;
import mx.unam.poo.aplicacionEjemplo.reglasNegocio.Producto;
import mx.unam.poo.aplicacionEjemplo.reglasNegocio.ReglasNegocioException;
import mx.unam.poo.aplicacionEjemplo.reglasNegocio.Venta;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository.CatalogoProductosAdapter;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.util.Logger;

public class SesionVenta {
    private static final SesionVenta instancia = new SesionVenta();
    private Venta ventaActual;
    private CatalogoVentas catalogoVentas;
    private boolean ventaActiva;

    private SesionVenta() {
        this.catalogoVentas = new CatalogoVentas();
        this.ventaActiva = false;
    }

    public static SesionVenta getInstancia() {
        return instancia;
    }

    public boolean iniciarVenta() {
        try {
            this.ventaActual = catalogoVentas.iniciarVenta();
            this.ventaActiva = true;
            return true;
        } catch (ReglasNegocioException e) {
            Logger.error("SesionVenta", "Error al iniciar venta", e);
            return false;
        }
    }

    public boolean agregarProducto(Producto producto, int cantidad) {
        if (!ventaActiva || ventaActual == null) {
            return false;
        }

        try {
            List<ItemVenta> items = ventaActual.getItems();
            for (ItemVenta item : items) {
                if (item.getProducto().getCodigo() == producto.getCodigo()) {
                    item.setCantidad(item.getCantidad() + cantidad);
                    return true;
                }
            }
            ItemVenta item = new ItemVenta(producto, cantidad);
            ventaActual.agregarItem(item);
            return true;
        } catch (Exception e) {
            Logger.error("SesionVenta", "Error al agregar producto", e);
            return false;
        }
    }

    public boolean confirmarVenta() {
        if (!ventaActiva || ventaActual == null) {
            return false;
        }

        try {
            for (ItemVenta item : ventaActual.getItems()) {
                CatalogoProductosAdapter.descontarStock(item.getProducto().getCodigo(), item.getCantidad());
            }

            catalogoVentas.confirmarVenta(ventaActual);
            double total = ventaActual.total();
            CatalogoProductosAdapter.actualizarTotalVenta(ventaActual.getCodigo(), total);
            this.ventaActual = null;
            this.ventaActiva = false;
            return true;
        } catch (ReglasNegocioException e) {
            Logger.error("SesionVenta", "Error al confirmar venta", e);
            return false;
        } catch (Exception e) {
            Logger.error("SesionVenta", "Error al confirmar venta", e);
            return false;
        }
    }

    public boolean cancelarVenta() {
        if (!ventaActiva || ventaActual == null) {
            return false;
        }

        try {
            for (ItemVenta item : ventaActual.getItems()) {
                CatalogoProductosAdapter.restaurarStock(item.getProducto().getCodigo(), item.getCantidad());
            }

            catalogoVentas.cancelarVenta(ventaActual);
            this.ventaActual = null;
            this.ventaActiva = false;
            return true;
        } catch (ReglasNegocioException e) {
            Logger.error("SesionVenta", "Error al cancelar venta", e);
            return false;
        } catch (Exception e) {
            Logger.error("SesionVenta", "Error al cancelar venta", e);
            return false;
        }
    }

    public Venta getVentaActual() {
        return ventaActual;
    }

    public boolean isVentaActiva() {
        return ventaActiva;
    }

    public int getCantidadItems() {
        if (ventaActual == null || ventaActual.getItems() == null) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < ventaActual.getItems().size(); i++) {
            total += ventaActual.getItems().get(i).getCantidad();
        }
        return total;
    }

    public double getTotalVenta() {
        if (ventaActual == null) {
            return 0.0;
        }
        return ventaActual.total();
    }

    public int obtenerCantidadDeProducto(int codigoProducto) {
        if (ventaActual == null) {
            return 0;
        }
        for (ItemVenta item : ventaActual.getItems()) {
            if (item.getProducto().getCodigo() == codigoProducto) {
                return item.getCantidad();
            }
        }
        return 0;
    }

    public List<ItemVenta> getItems() {
        if (ventaActual == null) {
            return Collections.emptyList();
        }
        return ventaActual.getItems();
    }

    public boolean eliminarItem(ItemVenta item) {
        if (ventaActual == null) {
            return false;
        }
        return ventaActual.getItems().remove(item);
    }

    public int getCodigoVenta() {
        if (ventaActual == null) {
            return 0;
        }
        return ventaActual.getCodigo();
    }
}
