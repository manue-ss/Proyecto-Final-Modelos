package co.edu.udistrital.proxy;

/**
 * Punto de entrada de consola para el modulo del patron Proxy.
 */
public class Main {

    /**
     * Inicia la aplicacion de consulta y administracion de rutas.
     *
     * @param args argumentos de linea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        new ClientProxy().run();
    }
}