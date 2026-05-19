package mx.unam.poo.aplicacionEjemplo.mvcjavafx.model;

import mx.unam.poo.aplicacionEjemplo.reglasNegocio.Producto;

public class ProductoConImagen extends Producto {
    private final String urlImagen;
    private double precioCompra;
    private int cantidadStock;

    public ProductoConImagen(int codigo, String descripcion, double precio, String urlImagen) {
        super(codigo, descripcion, precio);
        this.urlImagen = urlImagen;
    }

    public ProductoConImagen(int codigo, String descripcion, double precioVenta, String urlImagen, double precioCompra, int cantidadStock) {
        super(codigo, descripcion, precioVenta);
        this.urlImagen = urlImagen;
        this.precioCompra = precioCompra;
        this.cantidadStock = cantidadStock;
    }

    public String getUrlImagen() {
        return urlImagen;
    }

    public double getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(double precioCompra) {
        this.precioCompra = precioCompra;
    }

    public int getCantidadStock() {
        return cantidadStock;
    }

    public void setCantidadStock(int cantidadStock) {
        this.cantidadStock = cantidadStock;
    }

    public ProductoConImagen conUrlImagen(String nuevaUrl) {
        return new ProductoConImagen(getCodigo(), getDescripcion(), getPrecio(), nuevaUrl, precioCompra, cantidadStock);
    }
}
