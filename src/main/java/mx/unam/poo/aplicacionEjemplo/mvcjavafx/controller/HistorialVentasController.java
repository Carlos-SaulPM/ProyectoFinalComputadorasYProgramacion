package mx.unam.poo.aplicacionEjemplo.mvcjavafx.controller;

import java.util.List;

import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Duration;

import mx.unam.poo.aplicacionEjemplo.mvcjavafx.dto.DetalleVentaDTO;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.dto.VentaDTO;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository.VentaRepositorio;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository.VentaRepositorioImpl;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.util.*;

public class HistorialVentasController {

    @FXML
    private TableView<VentaDTO> tblVentas;

    @FXML
    private TableColumn<VentaDTO, Integer> colVentaCodigo;

    @FXML
    private TableColumn<VentaDTO, Double> colVentaTotal;

    @FXML
    private TableColumn<VentaDTO, String> colVentaFecha;

    @FXML
    private TableColumn<VentaDTO, String> colVentaEstado;

    @FXML
    private TableView<DetalleVentaDTO> tblDetalle;

    @FXML
    private TableColumn<DetalleVentaDTO, String> colDetalleProducto;

    @FXML
    private TableColumn<DetalleVentaDTO, Integer> colDetalleCantidad;

    @FXML
    private TableColumn<DetalleVentaDTO, Double> colDetallePrecio;

    @FXML
    private TableColumn<DetalleVentaDTO, Double> colDetalleSubtotal;

    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnPaginaAnterior;

    @FXML
    private Button btnPaginaSiguiente;

    @FXML
    private Label lblPaginaInfo;

    private VentaRepositorio ventaRepo;
    private ObservableList<VentaDTO> listaVentas;
    private ObservableList<DetalleVentaDTO> listaDetalle;
    private int paginaActual = 0;

    private int totalPaginas = 1;
    private PauseTransition temporizadorBusqueda;

    @FXML
    public void initialize() {
        ventaRepo = new VentaRepositorioImpl();
        listaVentas = FXCollections.observableArrayList();
        listaDetalle = FXCollections.observableArrayList();

        colVentaCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        CellFactoryUtil.configurarColumnaCodigo(colVentaCodigo);

        colVentaTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colVentaTotal.setCellFactory(CellFactoryUtil.monedaCellFactory());

        colVentaFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colVentaFecha.setCellFactory(CellFactoryUtil.fechaFormateadaCellFactory());

        colVentaEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colVentaEstado.setCellFactory(CellFactoryUtil.estadoVentaCellFactory());

        colDetalleProducto.setCellValueFactory(new PropertyValueFactory<>("producto"));

        colDetalleCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        CellFactoryUtil.configurarColumnaCantidad(colDetalleCantidad);

        colDetallePrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colDetallePrecio.setCellFactory(CellFactoryUtil.monedaSecundariaCellFactory());

        colDetalleSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colDetalleSubtotal.setCellFactory(CellFactoryUtil.monedaCellFactory());

        tblVentas.setItems(listaVentas);
        tblDetalle.setItems(listaDetalle);

        temporizadorBusqueda = new PauseTransition(Duration.millis(500));
        temporizadorBusqueda.setOnFinished(event -> {
            paginaActual = 0;
            cargarVentas();
        });

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            temporizadorBusqueda.stop();
            temporizadorBusqueda.playFromStart();
        });

        tblVentas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                cargarDetalle(seleccionada.getCodigo());
            } else {
                listaDetalle.clear();
            }
        });

        cargarVentas();
    }

    private void cargarVentas() {
        final String filtro = txtBuscar.getText();
        final int pagActual = paginaActual;

        EjecutorTareas.ejecutarAsync(() -> {
            int total = ventaRepo.contarVentasConFiltro(filtro);
            int totalPag = UtilidadPaginacion.calcularTotalPaginas(total, Configuracion.TAMANO_PAGINA);
            List<VentaDTO> ventas = ventaRepo.obtenerVentasConFiltro(filtro, Configuracion.TAMANO_PAGINA, pagActual * Configuracion.TAMANO_PAGINA);
            return new Object[]{ventas, totalPag};
        }, resultado -> {
            List<VentaDTO> ventas = (List<VentaDTO>) resultado[0];
            int totalPag = (int) resultado[1];
            listaVentas.clear();
            listaVentas.addAll(ventas);
            totalPaginas = totalPag;
            lblPaginaInfo.setText("Página " + (paginaActual + 1) + " de " + totalPaginas);
            btnPaginaAnterior.setDisable(paginaActual == 0);
            btnPaginaSiguiente.setDisable(paginaActual >= totalPaginas - 1);
            tblDetalle.getItems().clear();
        }, error -> {
            Logger.error("HistorialVentasController", "Error al cargar ventas", error);
        });
    }

    private void cargarDetalle(int codigoVenta) {
        EjecutorTareas.ejecutarAsync(() -> ventaRepo.obtenerDetalleVenta(codigoVenta),
                detalle -> {
                    listaDetalle.clear();
                    listaDetalle.addAll(detalle);
                },
                error -> Logger.error("HistorialVentasController", "Error al cargar detalle de venta", error));
    }

    @FXML
    private void onBuscarClick() {
        paginaActual = 0;
        cargarVentas();
    }

    @FXML
    private void onPaginaAnterior() {
        if (paginaActual > 0) {
            paginaActual--;
            cargarVentas();
        }
    }

    @FXML
    private void onPaginaSiguiente() {
        if (paginaActual < totalPaginas - 1) {
            paginaActual++;
            cargarVentas();
        }
    }
}
