package mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository;

import java.util.List;

import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;

public class ProductoRepositorioImpl implements ProductoRepositorio {

    @Override
    public List<ProductoConImagen> obtenerProductosPaginadosConStock(int limite, int desplazamiento) throws Exception {
        return CatalogoProductosAdapter.obtenerProductosPaginadosConStock(limite, desplazamiento);
    }

    @Override
    public int contarProductosConStock() throws Exception {
        return CatalogoProductosAdapter.contarProductosConStock();
    }

    @Override
    public List<ProductoConImagen> buscarConStock(String consulta) throws Exception {
        return CatalogoProductosAdapter.buscarConStock(consulta);
    }

    @Override
    public void crearProducto(ProductoConImagen producto) throws Exception {
        CatalogoProductosAdapter.crearProducto(producto);
    }

    @Override
    public void actualizarProducto(ProductoConImagen producto) throws Exception {
        CatalogoProductosAdapter.actualizarProducto(producto);
    }

    @Override
    public void eliminarProducto(int codigo) throws Exception {
        CatalogoProductosAdapter.eliminarProducto(codigo);
    }

    @Override
    public List<ProductoConImagen> obtenerProductosPaginadosConFiltro(String filtro, int limite, int desplazamiento) throws Exception {
        return CatalogoProductosAdapter.obtenerProductosPaginadosConFiltro(filtro, limite, desplazamiento);
    }

    @Override
    public int contarProductosConFiltro(String filtro) throws Exception {
        return CatalogoProductosAdapter.contarProductosConFiltro(filtro);
    }
}
