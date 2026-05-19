package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

public enum Vista {
    MAIN("MainView", "Punto de Venta"),
    ROLE_SELECTION("SeleccionModosView", "Selección de Rol"),
    ADMIN_DASHBOARD("AdminDashboardView", "Panel de Administrador"),
    PRODUCT_CRUD("ProductosCrudView", "Catálogo de Productos"),
    SALES_HISTORY("HistorialVentasView", "Historial de Ventas");

    private final String nombreArchivo;
    private final String titulo;
    private final String ruta;

    Vista(String nombreArchivo, String titulo) {
        this.nombreArchivo = nombreArchivo;
        this.titulo = titulo;
        this.ruta = "/mx/unam/poo/aplicacionEjemplo/mvcjavafx/" + nombreArchivo + ".fxml";
    }

    public String getRuta() {
        return ruta;
    }

    public String getTitulo() {
        return titulo;
    }
}
