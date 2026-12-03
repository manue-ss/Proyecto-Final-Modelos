package co.edu.udistrital.state;

/**
 * Punto de entrada de consola para el modulo del patron State.
 */
public class Main {

    /**
     * Inicia la aplicacion de la maquina expendedora de tarjetas.
     *
     * @param args argumentos de linea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        new ClientState().run();
    }
}