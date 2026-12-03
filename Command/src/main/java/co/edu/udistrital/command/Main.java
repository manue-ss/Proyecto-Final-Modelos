package co.edu.udistrital.command;

/**
 * Punto de entrada de consola para el modulo del patron Command.
 */
public class Main {

    /**
     * Inicia la aplicacion de control de andenes y desvios.
     *
     * @param args argumentos de linea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        new ClientCommand().run();
    }
}