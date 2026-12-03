package co.edu.udistrital.facade;

/**
 * Punto de entrada de consola para el modulo del patron Facade.
 */
public class Main {

    /**
     * Inicia la aplicacion de despacho en terminal.
     *
     * @param args argumentos de linea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        new ClientFacade().run();
    }
}