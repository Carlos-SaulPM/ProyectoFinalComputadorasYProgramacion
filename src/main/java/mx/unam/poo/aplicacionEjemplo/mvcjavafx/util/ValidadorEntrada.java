package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import java.util.function.Function;

public final class ValidadorEntrada {
    private ValidadorEntrada() {
    }

    public static <T> T validarYConvertir(String entrada, Function<String, T> convertidor, T valorPorDefecto) {
        if (entrada == null || entrada.trim().isEmpty()) {
            return valorPorDefecto;
        }
        try {
            return convertidor.apply(entrada);
        } catch (Exception e) {
            return valorPorDefecto;
        }
    }

    public static Double parsearDouble(String texto, Double valorPorDefecto) {
        return validarYConvertir(texto, Double::parseDouble, valorPorDefecto);
    }

    public static Integer parsearInt(String texto, Integer valorPorDefecto) {
        return validarYConvertir(texto, Integer::parseInt, valorPorDefecto);
    }
}
