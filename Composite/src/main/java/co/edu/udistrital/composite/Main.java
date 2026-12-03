package co.edu.udistrital.composite;

/**
 * Punto de entrada de consola para ejecutar el modulo del patron Composite.
 */
public class Main {

    /**
     * Inicia el flujo de consulta y registro de ocupacion en la red.
     *
     * @param args argumentos de linea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        new ClientComposite().run();
    }
}