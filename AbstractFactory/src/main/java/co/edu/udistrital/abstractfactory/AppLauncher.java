package co.edu.udistrital.abstractfactory;

import javafx.application.Application;

/**
 * Lanzador principal que permite iniciar {@link StationSelectorApp} desde el classpath estándar.
 */
public final class AppLauncher {

    private AppLauncher() {
    }

    /**
     * Inicia la aplicación JavaFX delegando en {@link StationSelectorApp}.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        Application.launch(StationSelectorApp.class, args);
    }
}
