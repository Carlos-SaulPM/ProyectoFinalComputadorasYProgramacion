package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

public class UtilidadPaginacion {

    public static int calcularTotalPaginas(int totalElementos, int tamanoPagina) {
        int paginas = (totalElementos + tamanoPagina - 1) / tamanoPagina;
        return paginas == 0 ? 1 : paginas;
    }
}
