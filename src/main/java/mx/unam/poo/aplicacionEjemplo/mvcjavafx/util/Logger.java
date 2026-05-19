package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Logger {
    private static final String FORMATO = "[%s] [%-5s] %s: %s%n";
    private static final DateTimeFormatter FORMATEADOR = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Logger() {
    }

    public static void info(String origen, String mensaje) {
        System.out.printf(FORMATO, LocalDateTime.now().format(FORMATEADOR), "INFO", origen, mensaje);
    }

    public static void error(String origen, String mensaje, Throwable t) {
        System.err.printf(FORMATO, LocalDateTime.now().format(FORMATEADOR), "ERROR", origen, mensaje);
        if (t != null) {
            t.printStackTrace();
        }
    }

    public static void debug(String origen, String mensaje) {
        System.out.printf(FORMATO, LocalDateTime.now().format(FORMATEADOR), "DEBUG", origen, mensaje);
    }
}
