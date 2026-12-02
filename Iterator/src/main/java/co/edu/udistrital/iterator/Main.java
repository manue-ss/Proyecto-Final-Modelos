package co.edu.udistrital.iterator;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.iterator.controller.Client;
import co.edu.udistrital.iterator.model.Itinerary;
import co.edu.udistrital.iterator.model.RouteItinerary;
import co.edu.udistrital.iterator.view.ConsoleMenu;
import co.edu.udistrital.iterator.view.IItineraryView;
import co.edu.udistrital.iterator.view.ItineraryView;

/**
 * Punto de entrada y raíz de composición del módulo Iterator.
 */
public final class Main {

    private Main() {
    }

    /**
     * Compone las dependencias del patrón Iterator, el controlador y la vista
     * de consola.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();

        IItineraryView view = new ItineraryView(out);
        Itinerary itinerary = new RouteItinerary("Corredor Troncal Norte-Sur");
        Client client = new Client(itinerary, view);
        ConsoleMenu menu = new ConsoleMenu(client, in, out);

        menu.start();
    }
}
