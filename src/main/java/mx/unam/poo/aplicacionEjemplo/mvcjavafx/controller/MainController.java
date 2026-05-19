package mx.unam.poo.aplicacionEjemplo.mvcjavafx.controller;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository.ProductoRepositorio;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository.ProductoRepositorioImpl;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.ServicioVenta;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.command.AgregarProductoCommand;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.command.CancelarVentaCommand;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.command.ConfirmarVentaCommand;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.command.ResultadoAgregar;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.service.command.ResultadoVenta;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.util.*;

public class MainController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnBuscar;

    @FXML
    private Button btnCarrito;

    @FXML
    private Label lblContadorCarrito;

    @FXML
    private Label lblTotal;

    @FXML
    private Label lblInfoVenta;

    @FXML
    private ScrollPane scrollProductos;

    @FXML
    private GridPane gridProductos;

    @FXML
    private VBox panelCarrito;

    @FXML
    private VBox listaCarrito;

    @FXML
    private Button btnConfirmar;

    @FXML
    private Button btnCancelar;

    @FXML
    private Button btnCerrarCarrito;

    @FXML
    private Button btnRegresar;

    @FXML
    private Button btnPaginaAnterior;

    @FXML
    private Button btnPaginaSiguiente;

    @FXML
    private Label lblPaginaInfo;

    private ProductoRepositorio productRepo;
    private ServicioVenta servicioVenta;
    private ObservableList<ProductoConImagen> productosLista;
    private int paginaActual = 0;
    private int totalPaginas = 1;
    private Timeline debounceBusqueda;

    private CartPanelManager cartManager;
    private ProductGridManager gridManager;

    @FXML
    public void initialize() {
        productRepo = new ProductoRepositorioImpl();
        servicioVenta = new ServicioVenta();
        productosLista = FXCollections.observableArrayList();

        cartManager = new CartPanelManager(panelCarrito, listaCarrito, lblContadorCarrito,
                lblTotal, btnConfirmar, btnCancelar, servicioVenta);
        gridManager = new ProductGridManager(gridProductos, scrollProductos, this::agregarAlCarrito);

        panelCarrito.setVisible(false);
        panelCarrito.setTranslateX(Configuracion.PANEL_CARRITO_TRANSLATE_X);

        establecerEstadoInfoVenta("Sin venta activa", "info-default");

        debounceBusqueda = new Timeline();
        debounceBusqueda.getKeyFrames().add(new KeyFrame(Duration.millis(Configuracion.RETRASO_DEBOUNCE_MS)));
        debounceBusqueda.setOnFinished(event -> filtrarProductos(txtBuscar.getText()));

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            debounceBusqueda.stop();
            debounceBusqueda.playFromStart();
        });

        cargarProductos();
    }

    private void cargarProductos() {
        EjecutorTareas.ejecutarAsync(() -> {
            int total = productRepo.contarProductosConStock();
            int totalPag = UtilidadPaginacion.calcularTotalPaginas(total, Configuracion.TAMANO_PAGINA);
            List<ProductoConImagen> productos = productRepo.obtenerProductosPaginadosConStock(
                    Configuracion.TAMANO_PAGINA, paginaActual * Configuracion.TAMANO_PAGINA);
            ImageCache.precargarImagenes(extraerUrls(productos));
            return new Object[]{productos, totalPag};
        }, resultado -> {
            List<ProductoConImagen> productos = (List<ProductoConImagen>) resultado[0];
            int totalPag = (int) resultado[1];

            gridManager.crearTarjetasProvisionales(productos);

            productosLista.clear();
            productosLista.addAll(productos);
            totalPaginas = totalPag;
            gridManager.actualizarGrid(productosLista);
            actualizarControlesPaginacion();

            UtilidadAnimacion.accionRetrasada(Duration.millis(50), gridManager::limpiarTarjetasProvisionales);
        }, error -> {
            Logger.error("MainController", "Error al cargar productos", error);
        });
    }

    private void filtrarProductos(String consulta) {
        if (consulta == null || consulta.trim().isEmpty()) {
            gridManager.actualizarGrid(productosLista);
            return;
        }

        EjecutorTareas.ejecutarAsync(() -> {
            List<ProductoConImagen> resultados = productRepo.buscarConStock(consulta);
            ImageCache.precargarImagenes(extraerUrls(resultados));
            return resultados;
        }, gridManager::actualizarGrid, error -> {
            Logger.error("MainController", "Error al buscar productos", error);
        });
    }

    private List<String> extraerUrls(List<ProductoConImagen> productos) {
        List<String> urls = new ArrayList<>();
        for (ProductoConImagen p : productos) {
            urls.add(p.getUrlImagen());
        }
        return urls;
    }

    private void actualizarControlesPaginacion() {
        lblPaginaInfo.setText("Página " + (paginaActual + 1) + " de " + totalPaginas);
        btnPaginaAnterior.setDisable(paginaActual == 0);
        btnPaginaSiguiente.setDisable(paginaActual >= totalPaginas - 1);
    }

    @FXML
    private void onBuscarClick() {
        debounceBusqueda.stop();
        filtrarProductos(txtBuscar.getText());
    }

    @FXML
    private void onPaginaAnterior() {
        if (paginaActual > 0) {
            paginaActual--;
            cargarProductos();
        }
    }

    @FXML
    private void onPaginaSiguiente() {
        if (paginaActual < totalPaginas - 1) {
            paginaActual++;
            cargarProductos();
        }
    }

    @FXML
    private void onCarritoClick() {
        if (panelCarrito.isVisible()) {
            cartManager.ocultar();
        } else {
            cartManager.mostrar();
        }
    }

    @FXML
    private void onCerrarCarritoClick() {
        cartManager.ocultar();
    }

    private void agregarAlCarrito(ProductoConImagen producto) {
        ResultadoAgregar resultado = new AgregarProductoCommand(servicioVenta, producto).ejecutar();

        switch (resultado.getEstado()) {
            case STOCK_INSUFICIENTE:
                ModalUtil.mostrarError("Stock insuficiente",
                        "Solo hay " + producto.getCantidadStock() + " unidades disponibles de " + producto.getDescripcion());
                break;
            case VENTA_INICIADA:
                establecerEstadoInfoVenta("Venta #" + resultado.getCodigoVentaNuevo(), "info-active");
                cartManager.actualizarControles(true);
                cartManager.actualizarLista();
                cartManager.actualizarContador();
                break;
            case EXITO:
                cartManager.actualizarLista();
                cartManager.actualizarContador();
                break;
            case ERROR:
                ModalUtil.mostrarError("Error", "No se pudo agregar el producto al carrito.");
                break;
        }
    }

    @FXML
    private void onConfirmarClick() {
        if (!servicioVenta.isVentaActiva()) {
            return;
        }

        if (!ModalUtil.confirmarVenta(servicioVenta.getTotalVenta(), servicioVenta.getCantidadItems())) {
            return;
        }

        ResultadoVenta resultado = new ConfirmarVentaCommand(servicioVenta).ejecutar();

        if (resultado.getEstado() == ResultadoVenta.Estado.EXITO) {
            ModalUtil.mostrarExito("Venta confirmada", "La venta se registró correctamente.");
            establecerEstadoInfoVenta("Venta confirmada", "info-active");
            cartManager.limpiarVistaCarrito();
            restablecerInfoVentaConRetraso();
        }
    }

    @FXML
    private void onCancelarClick() {
        if (!ModalUtil.confirmarCancelarVenta()) {
            return;
        }

        ResultadoVenta resultado = new CancelarVentaCommand(servicioVenta).ejecutar();

        if (resultado.getEstado() == ResultadoVenta.Estado.EXITO) {
            establecerEstadoInfoVenta("Venta cancelada", "info-cancelled");
            cartManager.limpiarVistaCarrito();
            restablecerInfoVentaConRetraso();
        }
    }

    private void establecerEstadoInfoVenta(String texto, String estiloClase) {
        lblInfoVenta.setText(texto);
        lblInfoVenta.getStyleClass().clear();
        lblInfoVenta.getStyleClass().add(estiloClase);
    }

    private void restablecerInfoVentaConRetraso() {
        UtilidadAnimacion.accionRetrasada(Duration.millis(Configuracion.RETRASO_RESET_INFO_MS), () -> {
            establecerEstadoInfoVenta("Sin venta activa", "info-default");
        }).play();
    }

    @FXML
    private void onRegresar(ActionEvent event) {
        EnrutadorVistas.navegar(event, Vista.ROLE_SELECTION);
    }
}
