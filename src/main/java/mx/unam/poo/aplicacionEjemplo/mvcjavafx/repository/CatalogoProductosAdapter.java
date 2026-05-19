package mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import mx.unam.poo.aplicacionEjemplo.accesoDatos.BaseDatos;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.dto.DetalleVentaDTO;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.model.ProductoConImagen;
import mx.unam.poo.aplicacionEjemplo.mvcjavafx.dto.VentaDTO;

public class CatalogoProductosAdapter {

    public static List<ProductoConImagen> obtenerProductosPaginadosConFiltro(String filtro, int limite, int desplazamiento) throws Exception {
        BaseDatos db = new BaseDatos();

        String sql = "SELECT codigo, descripcion, precio, url_imagen, precio_compra, cantidad_stock FROM productos";

        if (filtro != null && !filtro.trim().isEmpty()) {
            sql += " WHERE descripcion LIKE ? OR CAST(codigo AS CHAR) LIKE ?";
        }
        sql += " LIMIT ? OFFSET ?";
        db.crearConsultaParametros(sql);
        int indice = 1;

        if (filtro != null && !filtro.trim().isEmpty()) {
            String patron = "%" + filtro + "%";
            db.asignarParametroCadena(indice++, patron);
            db.asignarParametroCadena(indice++, patron);
        }
        db.asignarParametroEntero(indice++, limite);
        db.asignarParametroEntero(indice++, desplazamiento);

        List<Map<String, Object>> resultados = db.ejecutarConsultaParametros();
        List<ProductoConImagen> lista = new java.util.ArrayList<>();

        for (Map<String, Object> fila : resultados) {
            int codigo = ((Number) fila.get("codigo")).intValue();
            String descripcion = (String) fila.get("descripcion");
            double precio = ((Number) fila.get("precio")).doubleValue();
            String urlImagen = (String) fila.get("url_imagen");
            double precioCompra = fila.get("precio_compra") != null ? ((Number) fila.get("precio_compra")).doubleValue() : 0.0;
            int cantidadStock = fila.get("cantidad_stock") != null ? ((Number) fila.get("cantidad_stock")).intValue() : 0;
            lista.add(new ProductoConImagen(codigo, descripcion, precio, urlImagen, precioCompra, cantidadStock));
        }
        return lista;
    }

    public static int contarProductosConFiltro(String filtro) throws Exception {
        BaseDatos db = new BaseDatos();
        String sql = "SELECT COUNT(*) FROM productos";
        if (filtro != null && !filtro.trim().isEmpty()) {
            sql += " WHERE descripcion LIKE ? OR CAST(codigo AS CHAR) LIKE ?";
        }
        db.crearConsultaParametros(sql);
        if (filtro != null && !filtro.trim().isEmpty()) {
            String patron = "%" + filtro + "%";
            db.asignarParametroCadena(1, patron);
            db.asignarParametroCadena(2, patron);
        }
        return db.ejecutarEscalar();
    }

    public static void crearProducto(ProductoConImagen producto) throws Exception {
        Connection conexion = null;
        PreparedStatement ps = null;
        try {
            conexion = PoolConexiones.obtenerConexion();
            ps = conexion.prepareStatement("INSERT INTO productos (descripcion, precio, url_imagen, precio_compra, cantidad_stock) VALUES (?, ?, ?, ?, ?)");
            ps.setString(1, producto.getDescripcion());
            ps.setDouble(2, producto.getPrecio());
            ps.setString(3, producto.getUrlImagen());
            ps.setDouble(4, producto.getPrecioCompra());
            ps.setInt(5, producto.getCantidadStock());
            ps.executeUpdate();
        } finally {
            try {
                if (ps != null) ps.close();
            } catch (SQLException e) {
            }
            PoolConexiones.liberarConexion(conexion);
        }
    }

    public static void actualizarProducto(ProductoConImagen producto) throws Exception {
        Connection conexion = null;
        PreparedStatement ps = null;
        try {
            conexion = PoolConexiones.obtenerConexion();
            ps = conexion.prepareStatement("UPDATE productos SET descripcion=?, precio=?, url_imagen=?, precio_compra=?, cantidad_stock=? WHERE codigo=?");
            ps.setString(1, producto.getDescripcion());
            ps.setDouble(2, producto.getPrecio());
            ps.setString(3, producto.getUrlImagen());
            ps.setDouble(4, producto.getPrecioCompra());
            ps.setInt(5, producto.getCantidadStock());
            ps.setInt(6, producto.getCodigo());
            ps.executeUpdate();
        } finally {
            try {
                if (ps != null) ps.close();
            } catch (SQLException e) {
            }
            PoolConexiones.liberarConexion(conexion);
        }
    }

    public static void eliminarProducto(int codigo) throws Exception {
        Connection conexion = null;
        PreparedStatement ps = null;
        try {
            conexion = PoolConexiones.obtenerConexion();
            ps = conexion.prepareStatement("DELETE FROM productos WHERE codigo=?");
            ps.setInt(1, codigo);
            ps.executeUpdate();
        } finally {
            try {
                if (ps != null) ps.close();
            } catch (SQLException e) {
            }
            PoolConexiones.liberarConexion(conexion);
        }
    }

    public static List<VentaDTO> obtenerVentasConFiltro(String filtro, int limite, int desplazamiento) throws Exception {
        BaseDatos db = new BaseDatos();
        String sql = "SELECT v.codigo, v.fecha, v.estado, COALESCE(SUM(iv.cantidad * p.precio), 0) AS total FROM ventas v LEFT JOIN itemsVenta iv ON v.codigo = iv.codigoVenta LEFT JOIN productos p ON iv.codigoProducto = p.codigo";
        if (filtro != null && !filtro.trim().isEmpty()) {
            sql += " WHERE CAST(v.codigo AS CHAR) LIKE ? OR LOWER(v.estado) LIKE ?";
        }
        sql += " GROUP BY v.codigo, v.fecha, v.estado ORDER BY v.fecha DESC LIMIT ? OFFSET ?";
        db.crearConsultaParametros(sql);
        int indice = 1;
        if (filtro != null && !filtro.trim().isEmpty()) {
            String patron = "%" + filtro.toLowerCase() + "%";
            db.asignarParametroCadena(indice++, patron);
            db.asignarParametroCadena(indice++, patron);
        }
        db.asignarParametroEntero(indice++, limite);
        db.asignarParametroEntero(indice++, desplazamiento);
        List<Map<String, Object>> resultados = db.ejecutarConsultaParametros();
        List<VentaDTO> lista = new java.util.ArrayList<>();
        for (Map<String, Object> fila : resultados) {
            int codigo = ((Number) fila.get("codigo")).intValue();
            String fecha = fila.get("fecha") != null ? fila.get("fecha").toString() : "";
            double total = ((Number) fila.get("total")).doubleValue();
            String estado = (String) fila.get("estado");
            lista.add(new VentaDTO(codigo, fecha, total, estado));
        }
        return lista;
    }

    public static int contarVentasConFiltro(String filtro) throws Exception {
        BaseDatos db = new BaseDatos();
        String sql = "SELECT COUNT(*) FROM (SELECT v.codigo FROM ventas v";
        if (filtro != null && !filtro.trim().isEmpty()) {
            sql += " WHERE CAST(v.codigo AS CHAR) LIKE ? OR LOWER(v.estado) LIKE ?";
        }
        sql += " GROUP BY v.codigo) AS sub";
        db.crearConsultaParametros(sql);
        if (filtro != null && !filtro.trim().isEmpty()) {
            String patron = "%" + filtro.toLowerCase() + "%";
            db.asignarParametroCadena(1, patron);
            db.asignarParametroCadena(2, patron);
        }
        return db.ejecutarEscalar();
    }

    public static List<DetalleVentaDTO> obtenerDetalleVenta(int codigoVenta) throws Exception {
        BaseDatos db = new BaseDatos();
        db.crearConsultaParametros("SELECT iv.cantidad, p.descripcion, p.precio FROM itemsVenta iv JOIN productos p ON iv.codigoProducto = p.codigo WHERE iv.codigoVenta = ?");
        db.asignarParametroEntero(1, codigoVenta);
        List<Map<String, Object>> resultados = db.ejecutarConsultaParametros();
        List<DetalleVentaDTO> lista = new java.util.ArrayList<>();
        for (Map<String, Object> fila : resultados) {
            int cantidad = ((Number) fila.get("cantidad")).intValue();
            String descripcion = (String) fila.get("descripcion");
            double precio = ((Number) fila.get("precio")).doubleValue();
            double subtotal = cantidad * precio;
            lista.add(new DetalleVentaDTO(descripcion, cantidad, precio, subtotal));
        }
        return lista;
    }

    public static void actualizarTotalVenta(int codigoVenta, double total) throws Exception {
        Connection conexion = null;
        PreparedStatement ps = null;
        try {
            conexion = PoolConexiones.obtenerConexion();
            ps = conexion.prepareStatement("UPDATE ventas SET total = ? WHERE codigo = ?");
            ps.setDouble(1, total);
            ps.setInt(2, codigoVenta);
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                }
            }
            PoolConexiones.liberarConexion(conexion);
        }
    }

    public static List<ProductoConImagen> obtenerProductosPaginadosConStock(int limite, int desplazamiento) throws Exception {
        BaseDatos db = new BaseDatos();
        db.crearConsultaParametros("SELECT codigo, descripcion, precio, url_imagen, precio_compra, cantidad_stock FROM productos WHERE cantidad_stock > 0 LIMIT ? OFFSET ?");
        db.asignarParametroEntero(1, limite);
        db.asignarParametroEntero(2, desplazamiento);
        List<Map<String, Object>> resultados = db.ejecutarConsultaParametros();
        List<ProductoConImagen> lista = new java.util.ArrayList<>();
        for (Map<String, Object> fila : resultados) {
            int codigo = ((Number) fila.get("codigo")).intValue();
            String descripcion = (String) fila.get("descripcion");
            double precio = ((Number) fila.get("precio")).doubleValue();
            String urlImagen = (String) fila.get("url_imagen");
            double precioCompra = fila.get("precio_compra") != null ? ((Number) fila.get("precio_compra")).doubleValue() : 0.0;
            int cantidadStock = fila.get("cantidad_stock") != null ? ((Number) fila.get("cantidad_stock")).intValue() : 0;
            lista.add(new ProductoConImagen(codigo, descripcion, precio, urlImagen, precioCompra, cantidadStock));
        }
        return lista;
    }

    public static int contarProductosConStock() throws Exception {
        BaseDatos db = new BaseDatos();
        db.crearConsultaParametros("SELECT COUNT(*) FROM productos WHERE cantidad_stock > 0");
        return db.ejecutarEscalar();
    }

    public static List<ProductoConImagen> buscarConStock(String consulta) throws Exception {
        BaseDatos db = new BaseDatos();
        db.crearConsultaParametros("SELECT codigo, descripcion, precio, url_imagen, precio_compra, cantidad_stock FROM productos WHERE cantidad_stock > 0 AND (descripcion LIKE ? OR CAST(codigo AS CHAR) LIKE ?)");
        String patron = "%" + consulta + "%";
        db.asignarParametroCadena(1, patron);
        db.asignarParametroCadena(2, patron);
        List<Map<String, Object>> resultados = db.ejecutarConsultaParametros();
        List<ProductoConImagen> lista = new java.util.ArrayList<>();
        for (Map<String, Object> fila : resultados) {
            int codigo = ((Number) fila.get("codigo")).intValue();
            String descripcion = (String) fila.get("descripcion");
            double precio = ((Number) fila.get("precio")).doubleValue();
            String urlImagen = (String) fila.get("url_imagen");
            double precioCompra = fila.get("precio_compra") != null ? ((Number) fila.get("precio_compra")).doubleValue() : 0.0;
            int cantidadStock = fila.get("cantidad_stock") != null ? ((Number) fila.get("cantidad_stock")).intValue() : 0;
            lista.add(new ProductoConImagen(codigo, descripcion, precio, urlImagen, precioCompra, cantidadStock));
        }
        return lista;
    }

    public static void descontarStock(int codigoProducto, int cantidad) throws Exception {
        Connection conexion = null;
        PreparedStatement ps = null;
        try {
            conexion = PoolConexiones.obtenerConexion();
            ps = conexion.prepareStatement("UPDATE productos SET cantidad_stock = cantidad_stock - ? WHERE codigo = ? AND cantidad_stock >= ?");
            ps.setInt(1, cantidad);
            ps.setInt(2, codigoProducto);
            ps.setInt(3, cantidad);
            int afectadas = ps.executeUpdate();
            if (afectadas == 0) {
                throw new Exception("Stock insuficiente para producto código " + codigoProducto);
            }
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                }
            }
            PoolConexiones.liberarConexion(conexion);
        }
    }

    public static void restaurarStock(int codigoProducto, int cantidad) throws Exception {
        Connection conexion = null;
        PreparedStatement ps = null;
        try {
            conexion = PoolConexiones.obtenerConexion();
            ps = conexion.prepareStatement("UPDATE productos SET cantidad_stock = cantidad_stock + ? WHERE codigo = ?");
            ps.setInt(1, cantidad);
            ps.setInt(2, codigoProducto);
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                }
            }
            PoolConexiones.liberarConexion(conexion);
        }
    }
}
