/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.unam.poo.aplicacionEjemplo.reglasNegocio;

/**
 *
 * @author jcrm
 */
public class ReglasNegocioException extends Exception {


    public ReglasNegocioException(String mensaje, Throwable thrown) {
        super(thrown);
    }

    public ReglasNegocioException(String s) {
        super(s);
    }
    
    
    
}
