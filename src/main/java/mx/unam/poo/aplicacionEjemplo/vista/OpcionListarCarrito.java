package mx.unam.poo.aplicacionEjemplo.vista;

import mx.unam.poo.aplicacionEjemplo.reglasNegocio.ItemVenta;
import mx.unam.poo.aplicacionEjemplo.reglasNegocio.ReglasNegocioException;

/**
 * Representa la opción de listar el carrito de compras.
 *
 * @version 1, 18/03/2022
 * @author JCRM
 */
public class OpcionListarCarrito extends Opcion {

    /**
     * Constructor de OpcionListarCarrito. Construye una instancia de la opción
     * con sus datos básicos.
     *
     * @param codigo El código de la opción.
     */
    public OpcionListarCarrito(int codigo) {
        setCodigo(codigo);
        setDescripcion("Listar Carrito de Compras");
    }

    /**
     * Ejecuta la acción asociada a la opción.
     *
     * @throws OpcionInvalidaException Si la opción no fue ejecutada
     * exitosamente.
     */
    @Override
    public void ejecutarAccion() throws OpcionInvalidaException, ReglasNegocioException {
        if (PuntoDeVenta.getVenta() == null) {
            throw new OpcionInvalidaException("La venta no fue iniciada.");
        }

        if (PuntoDeVenta.getVenta().getItems().isEmpty()) {
            System.out.printf("Carrito vacío.%n");
        } else {
            System.out.printf("Carrito de Compras%n");
            System.out.printf("------------------%n%n");

            System.out.printf("Items: %d%n", PuntoDeVenta.getVenta().getItems().size());
            System.out.printf("%7s\t%30s\t%9s\t%s%n", "Codigo", "Producto", "Cantidad", "Sub Total");

            for (ItemVenta item : PuntoDeVenta.getVenta().getItems()) {
                System.out.printf("%7s\t%30s\t%9s\t%f%n",
                        item.getCodigo(),
                        item.getProducto().getDescripcion(),
                        item.getCantidad(),
                        item.calcularTotal());
            }
        }

    }

}
