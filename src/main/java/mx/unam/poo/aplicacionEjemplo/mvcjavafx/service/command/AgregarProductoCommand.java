package mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.command;

import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.ServicioVenta;

public class AgregarProductoCommand {

    private final ServicioVenta servicio;
    private final ProductoConImagen producto;

    public AgregarProductoCommand(ServicioVenta servicio, ProductoConImagen producto) {
        this.servicio = servicio;
        this.producto = producto;
    }

    public ResultadoAgregar ejecutar() {
        int stockActual = producto.getCantidadStock();
        int cantidadEnCarrito = servicio.obtenerCantidadEnCarrito(producto.getCodigo());

        if (cantidadEnCarrito >= stockActual) {
            return new ResultadoAgregar(ResultadoAgregar.Estado.STOCK_INSUFICIENTE);
        }

        boolean ventaIniciadaAhora = false;
        if (!servicio.isVentaActiva()) {
            boolean ok = servicio.iniciarVenta();
            if (!ok) {
                return new ResultadoAgregar(ResultadoAgregar.Estado.ERROR);
            }
            ventaIniciadaAhora = true;
        }

        boolean ok = servicio.agregarProducto(producto);
        if (!ok) {
            return new ResultadoAgregar(ResultadoAgregar.Estado.ERROR);
        }

        if (ventaIniciadaAhora) {
            return new ResultadoAgregar(ResultadoAgregar.Estado.VENTA_INICIADA, servicio.getCodigoVenta());
        }

        return new ResultadoAgregar(ResultadoAgregar.Estado.EXITO);
    }
}
