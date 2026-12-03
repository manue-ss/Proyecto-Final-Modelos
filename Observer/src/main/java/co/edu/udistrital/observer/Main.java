package co.edu.udistrital.observer;

/**
 * Punto de entrada de consola para el modulo del patron Observer.
 */
public class Main {

    /**
     * Inicia la aplicacion de monitoreo y notificacion de estado de linea.
     *
     * @param args argumentos de linea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        new ClientObserver().run();
    }
}