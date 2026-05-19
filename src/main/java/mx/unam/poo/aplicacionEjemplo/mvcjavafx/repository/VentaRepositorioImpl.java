package mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository;

import java.util.List;

import mx.unam.poo.aplicacionEjemplo.mvcjavafx.dto.DetalleVentaDTO;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.dto.VentaDTO;

public class VentaRepositorioImpl implements VentaRepositorio {

    @Override
    public List<VentaDTO> obtenerVentasConFiltro(String filtro, int limite, int desplazamiento) throws Exception {
        return CatalogoProductosAdapter.obtenerVentasConFiltro(filtro, limite, desplazamiento);
    }

    @Override
    public int contarVentasConFiltro(String filtro) throws Exception {
        return CatalogoProductosAdapter.contarVentasConFiltro(filtro);
    }

    @Override
    public List<DetalleVentaDTO> obtenerDetalleVenta(int codigoVenta) throws Exception {
        return CatalogoProductosAdapter.obtenerDetalleVenta(codigoVenta);
    }
}
