package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

public final class UtilidadFormato {
    private static final String FORMATO_MONEDA = "$%.2f";

    private UtilidadFormato() {
    }

    public static String formatearMoneda(double monto) {
        return String.format(FORMATO_MONEDA, monto);
    }

}
