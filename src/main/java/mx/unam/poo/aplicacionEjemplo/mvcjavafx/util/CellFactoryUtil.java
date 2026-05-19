package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

public final class CellFactoryUtil {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private CellFactoryUtil() {
    }

    public static <T> Callback<TableColumn<T, Double>, TableCell<T, Double>> monedaCellFactory() {
        return column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(UtilidadFormato.formatearMoneda(item));
                }
            }
        };
    }

    public static <T> Callback<TableColumn<T, Double>, TableCell<T, Double>> monedaSecundariaCellFactory() {
        return column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(UtilidadFormato.formatearMoneda(item));
                }
            }
        };
    }

    public static <T> Callback<TableColumn<T, Integer>, TableCell<T, Integer>> stockCellFactory() {
        return column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                }
            }
        };
    }

    public static <T> Callback<TableColumn<T, String>, TableCell<T, String>> fechaFormateadaCellFactory() {
        return column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    try {
                        LocalDateTime dt = LocalDateTime.parse(item);
                        setText(dt.format(DATE_TIME_FORMATTER));
                    } catch (Exception e) {
                        setText(item);
                    }
                }
            }
        };
    }

    public static <T> Callback<TableColumn<T, String>, TableCell<T, String>> estadoVentaCellFactory() {
        return column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toUpperCase());
                }
            }
        };
    }

    public static <T> void configurarColumnaCodigo(TableColumn<T, Integer> columna) {
        columna.setStyle("-fx-alignment: CENTER;");
    }

    public static <T> void configurarColumnaCantidad(TableColumn<T, Integer> columna) {
        columna.setStyle("-fx-alignment: CENTER;");
    }
}
