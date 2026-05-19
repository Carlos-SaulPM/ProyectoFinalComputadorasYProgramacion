package mx.unam.poo.aplicacionEjemplo.mvcjavafx.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;

import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.util.EnrutadorVistas;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.util.Logger;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.util.Vista;

public class AdminDashboardController {

    @FXML
    private StackPane adminContentArea;

    @FXML
    private Button btnProductCrud;

    @FXML
    private Button btnHistorialVentas;

    @FXML
    private Button btnRegresar;

    private Button botonActivo;

    @FXML
    public void initialize() {
        botonActivo = null;
    }

    @FXML
    private void mostrarProductos(ActionEvent event) {
        setBotonActivo(btnProductCrud);
        cargarVista(Vista.PRODUCT_CRUD);
    }

    @FXML
    private void mostrarHistorialVentas(ActionEvent event) {
        setBotonActivo(btnHistorialVentas);
        cargarVista(Vista.SALES_HISTORY);
    }

    private void setBotonActivo(Button boton) {
        if (botonActivo != null) {
            botonActivo.getStyleClass().remove("sidebar-btn-active");
        }
        boton.getStyleClass().add("sidebar-btn-active");
        botonActivo = boton;
    }

    private void cargarVista(Vista vista) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(vista.getRuta()));
            loader.load();
            Parent vistaLoader = loader.getRoot();
            adminContentArea.getChildren().clear();
            adminContentArea.getChildren().add(vistaLoader);
        } catch (Exception e) {
            Logger.error("AdminDashboardController", "Error al cargar vista: " + vista.getRuta(), e);
            adminContentArea.getChildren().clear();
            Label etiquetaError = new Label("Error al cargar la vista: " + vista.getRuta());
            etiquetaError.getStyleClass().add("placeholder-label");
            adminContentArea.getChildren().add(etiquetaError);
        }
    }

    @FXML
    private void onRegresar(ActionEvent event) {
        EnrutadorVistas.navegar(event, Vista.ROLE_SELECTION);
    }
}
