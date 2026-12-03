package co.edu.udistrital.decorator;

import co.edu.udistrital.decorator.controller.Client;
import co.edu.udistrital.decorator.controller.ITripOutput;
import co.edu.udistrital.decorator.model.FareConfig;
import co.edu.udistrital.decorator.view.TripConsoleMenu;
import co.edu.udistrital.decorator.view.TripConsoleView;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;

/**
 * Punto de entrada único (Composition Root) del módulo Decorator que compone
 * las dependencias y lanza el menú interactivo de consola.
 */
public final class Main {

    private Main() {
    }

    /**
     * Compone la configuración, las abstracciones de I/O, el controlador y la
     * vista de consola para iniciar la aplicación.
     *
     * @param args argumentos de línea de comandos recibidos al iniciar
     */
    public static void main(String[] args) {
        FareConfig fareConfig = ConfigLoader.loadDefault();
        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();
        ITripOutput tripOutput = new TripConsoleView(out);
        Client client = new Client(fareConfig, tripOutput);
        TripConsoleMenu menu = new TripConsoleMenu(client, in, out);
        try {
            menu.start();
        } finally {
            in.close();
        }
    }
}
