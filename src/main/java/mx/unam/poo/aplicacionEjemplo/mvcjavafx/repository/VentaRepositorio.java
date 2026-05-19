package mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository;

import java.util.List;

import mx.unam.poo.aplicacionEjemplo.mvcjavafx.dto.DetalleVentaDTO;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.dto.VentaDTO;

public interface VentaRepositorio {

    List<VentaDTO> obtenerVentasConFiltro(String filtro, int limite, int desplazamiento) throws Exception;

    int contarVentasConFiltro(String filtro) throws Exception;

    List<DetalleVentaDTO> obtenerDetalleVenta(int codigoVenta) throws Exception;
}
