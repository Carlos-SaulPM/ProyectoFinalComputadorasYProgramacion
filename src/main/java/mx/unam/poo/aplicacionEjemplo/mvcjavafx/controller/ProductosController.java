package mx.unam.poo.aplicacionEjemplo.mvcjavafx.controller;

import java.util.List;

import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository.ProductoRepositorio;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository.ProductoRepositorioImpl;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.util.*;

public class ProductosController {

    @FXML
    private TableView<ProductoConImagen> tablaProductos;

    @FXML
    private TableColumn<ProductoConImagen, Integer> colCodigo;

    @FXML
    private TableColumn<ProductoConImagen, String> colDescripcion;

    @FXML
    private TableColumn<ProductoConImagen, Double> colPrecioVenta;

    @FXML
    private TableColumn<ProductoConImagen, Double> colPrecioCompra;

    @FXML
    private TableColumn<ProductoConImagen, Integer> colStock;

    @FXML
    private TextField txtBuscarProducto;

    @FXML
    private Button btnNuevoProducto;

    @FXML
    private Button btnEditarProducto;

    @FXML
    private Button btnEliminarProducto;

    @FXML
    private VBox panelFormulario;

    @FXML
    private Label lblTituloFormulario;

    @FXML
    private Button btnCerrarFormulario;

    @FXML
    private TextField txtDescripcion;

    @FXML
    private TextField txtPrecioVenta;

    @FXML
    private TextField txtPrecioCompra;

    @FXML
    private TextField txtStock;

    @FXML
    private TextField txtUrlImagen;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnCancelarFormulario;

    @FXML
    private Button btnPaginaAnterior;

    @FXML
    private Button btnPaginaSiguiente;

    @FXML
    private Label lblPaginaInfo;

    private ProductoRepositorio productRepo;
    private ObservableList<ProductoConImagen> listaProductos;
    private boolean esNuevo = true;
    private boolean formularioVisible = false;
    private PauseTransition temporizadorBusqueda;
    private int paginaActual = 0;

    private int totalPaginas = 1;

    @FXML
    public void initialize() {
        productRepo = new ProductoRepositorioImpl();
        listaProductos = FXCollections.observableArrayList();

        temporizadorBusqueda = new PauseTransition(Duration.millis(500));
        temporizadorBusqueda.setOnFinished(event -> filtrarProductos());

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        CellFactoryUtil.configurarColumnaCodigo(colCodigo);

        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));

        colPrecioVenta.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colPrecioVenta.setCellFactory(CellFactoryUtil.monedaCellFactory());

        colPrecioCompra.setCellValueFactory(new PropertyValueFactory<>("precioCompra"));
        colPrecioCompra.setCellFactory(CellFactoryUtil.monedaSecundariaCellFactory());

        colStock.setCellValueFactory(new PropertyValueFactory<>("cantidadStock"));
        colStock.setCellFactory(CellFactoryUtil.stockCellFactory());

        tablaProductos.setItems(listaProductos);

        panelFormulario.setVisible(false);
        panelFormulario.setTranslateX(380);

        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            btnEditarProducto.setDisable(seleccionado == null);
            btnEliminarProducto.setDisable(seleccionado == null);
        });

        tablaProductos.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                ProductoConImagen seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
                if (seleccionado != null) {
                    onEditar();
                }
            }
        });

        txtBuscarProducto.textProperty().addListener((obs, anterior, nuevo) -> {
            temporizadorBusqueda.stop();
            temporizadorBusqueda.playFromStart();
        });

        cargarProductos();
    }

    private void cargarProductos() {
        final String filtro = txtBuscarProducto.getText();
        final int pagActual = paginaActual;

        EjecutorTareas.ejecutarAsync(() -> {
            int total = productRepo.contarProductosConFiltro(filtro);
            int totalPag = UtilidadPaginacion.calcularTotalPaginas(total, Configuracion.TAMANO_PAGINA);
            List<ProductoConImagen> productos = productRepo.obtenerProductosPaginadosConFiltro(filtro, Configuracion.TAMANO_PAGINA, pagActual * Configuracion.TAMANO_PAGINA);
            return new Object[]{productos, totalPag};
        }, resultado -> {
            List<ProductoConImagen> productos = (List<ProductoConImagen>) resultado[0];
            int totalPag = (int) resultado[1];
            listaProductos.clear();
            listaProductos.addAll(productos);
            totalPaginas = totalPag;
            lblPaginaInfo.setText("Página " + (paginaActual + 1) + " de " + totalPaginas);
            btnPaginaAnterior.setDisable(paginaActual == 0);
            btnPaginaSiguiente.setDisable(paginaActual >= totalPaginas - 1);
        }, error -> {
            Logger.error("ProductosController", "Error al cargar productos", error);
        });
    }

    private void filtrarProductos() {
        paginaActual = 0;
        cargarProductos();
    }

    private void cargarFormulario(ProductoConImagen producto) {
        txtDescripcion.setText(producto.getDescripcion());
        txtPrecioVenta.setText(String.valueOf(producto.getPrecio()));
        txtPrecioCompra.setText(String.valueOf(producto.getPrecioCompra()));
        txtStock.setText(String.valueOf(producto.getCantidadStock()));
        txtUrlImagen.setText(producto.getUrlImagen());
    }

    @FXML
    private void onNuevoProducto() {
        tablaProductos.getSelectionModel().clearSelection();
        limpiarCamposFormulario();
        lblTituloFormulario.setText("Nuevo Producto");
        esNuevo = true;
        mostrarFormulario();
    }

    @FXML
    private void onEditar() {
        ProductoConImagen seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        cargarFormulario(seleccionado);
        lblTituloFormulario.setText("Editar Producto #" + seleccionado.getCodigo());
        esNuevo = false;
        mostrarFormulario();
    }

    @FXML
    private void onGuardar() {
        String descripcion = txtDescripcion.getText().trim();
        String precioVentaStr = txtPrecioVenta.getText().trim();
        String precioCompraStr = txtPrecioCompra.getText().trim();
        String stockStr = txtStock.getText().trim();
        String urlImagen = txtUrlImagen.getText().trim();

        if (descripcion.isEmpty()) {
            ModalUtil.mostrarError("Descripción inválida", "La descripción no puede estar vacía.");
            return;
        }

        if (descripcion.length() > 30) {
            ModalUtil.mostrarError("Descripción inválida", "La descripción no puede exceder 30 caracteres.");
            return;
        }

        Double precioVenta = ValidadorEntrada.parsearDouble(precioVentaStr, -1.0);
        if (precioVenta == null || precioVenta <= 0) {
            ModalUtil.mostrarError("Precio de venta inválido", "Ingrese un precio de venta válido mayor a 0.");
            return;
        }

        Double precioCompra = ValidadorEntrada.parsearDouble(precioCompraStr, -1.0);
        if (precioCompra == null || precioCompra <= 0) {
            ModalUtil.mostrarError("Precio de compra inválido", "Ingrese un precio de compra válido mayor a 0.");
            return;
        }

        Integer stock = ValidadorEntrada.parsearInt(stockStr, -1);
        if (stock == null || stock <= 0) {
            ModalUtil.mostrarError("Stock inválido", "Ingrese un stock válido mayor a 0.");
            return;
        }

        try {
            ProductoConImagen producto;
            if (esNuevo) {
                producto = new ProductoConImagen(0, descripcion, precioVenta, urlImagen, precioCompra, stock);
                if (!ModalUtil.confirmarNuevoProducto(producto)) {
                    return;
                }
                productRepo.crearProducto(producto);
                ModalUtil.mostrarExito("Producto registrado", "El producto se registró correctamente.");
            } else {
                ProductoConImagen seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
                if (seleccionado == null) {
                    return;
                }
                producto = new ProductoConImagen(seleccionado.getCodigo(), descripcion, precioVenta, urlImagen, precioCompra, stock);
                if (!ModalUtil.confirmarEditarProducto(producto)) {
                    return;
                }
                productRepo.actualizarProducto(producto);
                ModalUtil.mostrarExito("Producto actualizado", "El producto se actualizó correctamente.");
            }

            cerrarFormulario();
            cargarProductos();
        } catch (Exception e) {
            Logger.error("ProductosController", "Error al guardar producto", e);
            ModalUtil.mostrarError("Error al guardar", "No se pudo guardar el producto. Intente nuevamente.");
        }
    }

    @FXML
    private void onEliminar() {
        ProductoConImagen seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }

        if (!ModalUtil.confirmarEliminarProducto(seleccionado)) {
            return;
        }

        try {
            productRepo.eliminarProducto(seleccionado.getCodigo());

            if (formularioVisible) {
                cerrarFormulario();
            }
            cargarProductos();
            ModalUtil.mostrarExito("Producto eliminado", "El producto se eliminó correctamente.");
        } catch (Exception e) {
            Logger.error("ProductosController", "Error al eliminar producto", e);
            ModalUtil.mostrarError("Error al eliminar", "No se pudo eliminar el producto. Intente nuevamente.");
        }
    }

    @FXML
    private void onCerrarFormulario() {
        cerrarFormulario();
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

    private void mostrarFormulario() {
        panelFormulario.setVisible(true);
        UtilidadAnimacion.deslizarEntrada(panelFormulario, Duration.millis(400)).play();
        formularioVisible = true;
    }

    private void cerrarFormulario() {
        UtilidadAnimacion.deslizarSalida(panelFormulario, Duration.millis(400), 380, () -> panelFormulario.setVisible(false)).play();
        formularioVisible = false;
    }

    private void limpiarCamposFormulario() {
        txtDescripcion.clear();
        txtPrecioVenta.clear();
        txtPrecioCompra.clear();
        txtStock.clear();
        txtUrlImagen.clear();
    }
}
