package co.edu.udistrital.adapter;

/**
 * Punto de entrada de consola para ejecutar el módulo del patrón Adapter.
 */
public class Main {

    /**
     * Inicia el flujo interactivo de cobro unificado de pasajes.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        new ClientAdapter().run();
    }
}