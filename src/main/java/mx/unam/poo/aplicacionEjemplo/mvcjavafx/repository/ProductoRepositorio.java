package mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository;

import java.util.List;

import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;

public interface ProductoRepositorio {

    List<ProductoConImagen> obtenerProductosPaginadosConStock(int limite, int desplazamiento) throws Exception;

    int contarProductosConStock() throws Exception;

    List<ProductoConImagen> buscarConStock(String consulta) throws Exception;

    void crearProducto(ProductoConImagen producto) throws Exception;

    void actualizarProducto(ProductoConImagen producto) throws Exception;

    void eliminarProducto(int codigo) throws Exception;

    List<ProductoConImagen> obtenerProductosPaginadosConFiltro(String filtro, int limite, int desplazamiento) throws Exception;

    int contarProductosConFiltro(String filtro) throws Exception;
}
