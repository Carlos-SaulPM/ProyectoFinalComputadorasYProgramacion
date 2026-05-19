package mx.unam.poo.aplicacionEjemplo.mvcjavafx.dto;

public class VentaDTO {

    private final int codigo;
    private final String fecha;
    private final double total;
    private final String estado;

    public VentaDTO(int codigo, String fecha, double total, String estado) {
        this.codigo = codigo;
        this.fecha = fecha;
        this.total = total;
        this.estado = estado;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getFecha() {
        return fecha;
    }

    public double getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }
}
