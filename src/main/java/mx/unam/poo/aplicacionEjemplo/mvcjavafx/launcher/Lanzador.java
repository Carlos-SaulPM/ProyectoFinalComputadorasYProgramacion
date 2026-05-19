package mx.unam.poo.aplicacionEjemplo.mvcjavafx.launcher;

import java.util.Scanner;

import mx.unam.poo.aplicacionEjemplo.vista.PuntoDeVenta;

public class Lanzador {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int opcion = 0;
        boolean javafxLanzado = false;

        do {
            System.out.println("Selecciona el modo de ejecucion:");
            System.out.println("1. Terminal");
            System.out.println("2. JavaFX");
            System.out.println("3. Salir");

            opcion = scanner.nextInt();

            switch (opcion) {
                case 1:
                    PuntoDeVenta.main(args);
                    break;
                case 2:
                    if (javafxLanzado) {
                        System.out.println("JavaFX ya fue lanzado. Reinicia la aplicacion para volver a usarlo.");
                    } else {
                        AppFX.main(args);
                        javafxLanzado = true;
                    }
                    break;
                case 3:
                    System.out.println("Saliendo...");
                    System.exit(0);
                default:
                    System.out.println("Opcion invalida");
            }
        } while (opcion != 3);

        scanner.close();
    }
}
