package mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.command;

import mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.ServicioVenta;

public class ConfirmarVentaCommand {

    private final ServicioVenta servicio;

    public ConfirmarVentaCommand(ServicioVenta servicio) {
        this.servicio = servicio;
    }

    public ResultadoVenta ejecutar() {
        if (!servicio.isVentaActiva()) {
            return new ResultadoVenta(ResultadoVenta.Estado.SIN_VENTA_ACTIVA);
        }

        boolean ok = servicio.confirmarVenta();
        if (ok) {
            return new ResultadoVenta(ResultadoVenta.Estado.EXITO);
        }
        return new ResultadoVenta(ResultadoVenta.Estado.ERROR);
    }
}
