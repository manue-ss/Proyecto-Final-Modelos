package co.edu.udistrital.visitor;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.visitor.controller.Client;
import co.edu.udistrital.visitor.model.IVehicleVisitor;
import co.edu.udistrital.visitor.model.ServiceCenterFleet;
import co.edu.udistrital.visitor.model.WheelRegistry;
import co.edu.udistrital.visitor.view.IVisitorView;
import co.edu.udistrital.visitor.view.VisitorConsoleMenu;
import co.edu.udistrital.visitor.view.VisitorConsoleView;

import java.util.Properties;

/**
 * Raíz de composición y lanzador único de la aplicación Visitor.
 */
public class Main {

    /**
     * Carga la configuración externa, ensambla las capas del módulo e inicia
     * la vista interactiva.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        ConfigLoader loader = new ConfigLoader();
        Properties properties = loader.loadProperties();
        WheelRegistry wheelCatalog = new WheelRegistry(loader.loadWheelSpecs());

        ServiceCenterFleet fleet = loader.createFleet(properties, wheelCatalog);
        IVehicleVisitor gasStation =
                loader.createGasStationVisitor(properties);
        IVehicleVisitor workshop =
                loader.createMechanicWorkshopVisitor(properties);

        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();

        IVisitorView view = new VisitorConsoleView(out);
        Client client = new Client(
                fleet, wheelCatalog, gasStation, workshop, view);
        VisitorConsoleMenu menu = new VisitorConsoleMenu(client, in, out);

        menu.start();
    }
}
