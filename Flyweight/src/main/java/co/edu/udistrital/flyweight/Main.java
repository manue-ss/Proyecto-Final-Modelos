package co.edu.udistrital.flyweight;

import co.edu.udistrital.flyweight.controller.Client;
import co.edu.udistrital.flyweight.model.FleetMap;
import co.edu.udistrital.flyweight.model.IFleetMap;
import co.edu.udistrital.flyweight.model.IStopTypeFactory;
import co.edu.udistrital.flyweight.model.StopTypeFactory;
import co.edu.udistrital.flyweight.view.ConsoleFleetMapView;
import co.edu.udistrital.flyweight.view.ConsoleMenu;
import co.edu.udistrital.flyweight.view.IFleetMapView;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.IOFactory;

/**
 * Punto de entrada y raíz de composición del sistema de monitoreo de flota y paradas
 * basado en el patrón GoF Flyweight.
 */
public class Main {

    /**
     * Compone las dependencias de modelo, vista y controlador e inicia el menú de consola.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();

        IStopTypeFactory typeFactory = new StopTypeFactory();
        IFleetMap fleetMap = new FleetMap(typeFactory);
        IFleetMapView view = new ConsoleFleetMapView(out);
        Client client = new Client(fleetMap, view);

        ConsoleMenu menu = new ConsoleMenu(client, in, out);
        menu.start();
    }
}
