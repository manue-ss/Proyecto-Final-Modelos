package co.edu.udistrital.mediator;

/**
 * Punto de entrada de consola para el modulo del patron Mediator.
 */
public class Main {

    /**
     * Inicia la aplicacion de coordinacion de interseccion multimodal.
     *
     * @param args argumentos de linea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        new ClientMediator().run();
    }
}