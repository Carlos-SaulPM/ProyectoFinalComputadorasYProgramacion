package mx.unam.poo.aplicacionEjemplo.mvcjavafx.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.util.EnrutadorVistas;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.util.Vista;

public class SeleccionDashboardController {

    @FXML
    private Button btnModoVentas;

    @FXML
    private Button btnModoAdmin;

    @FXML
    private void onModoVentas(ActionEvent event) {
        EnrutadorVistas.navegar(event, Vista.MAIN);
    }

    @FXML
    private void onModoAdmin(ActionEvent event) {
        EnrutadorVistas.navegar(event, Vista.ADMIN_DASHBOARD);
    }
}
