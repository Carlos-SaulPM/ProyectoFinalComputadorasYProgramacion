package mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.command;

public class ResultadoVenta {

    public enum Estado {
        EXITO,
        SIN_VENTA_ACTIVA,
        ERROR
    }

    private final Estado estado;

    public ResultadoVenta(Estado estado) {
        this.estado = estado;
    }

    public Estado getEstado() {
        return estado;
    }
}
