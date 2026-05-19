package mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.command;

public class ResultadoAgregar {

    public enum Estado {
        EXITO,
        STOCK_INSUFICIENTE,
        VENTA_INICIADA,
        ERROR
    }

    private final Estado estado;
    private final Integer codigoVentaNuevo;

    public ResultadoAgregar(Estado estado) {
        this(estado, null);
    }

    public ResultadoAgregar(Estado estado, Integer codigoVentaNuevo) {
        this.estado = estado;
        this.codigoVentaNuevo = codigoVentaNuevo;
    }

    public Estado getEstado() {
        return estado;
    }

    public Integer getCodigoVentaNuevo() {
        return codigoVentaNuevo;
    }
}
