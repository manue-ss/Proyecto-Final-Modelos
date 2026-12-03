package co.edu.udistrital.strategy;

/**
 * Punto de entrada de consola para el modulo del patron Strategy.
 */
public class Main {

    /**
     * Inicia la aplicacion de calculo de tarifa urbana.
     *
     * @param args argumentos de linea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        new ClientStrategy().run();
    }
}