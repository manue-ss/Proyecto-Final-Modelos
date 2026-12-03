package co.edu.udistrital.chainofres;

import co.edu.udistrital.chainofres.controller.Client;
import co.edu.udistrital.chainofres.model.ControlCenterHandler;
import co.edu.udistrital.chainofres.model.IncidentHandler;
import co.edu.udistrital.chainofres.model.LineSupervisorHandler;
import co.edu.udistrital.chainofres.model.StationOperatorHandler;
import co.edu.udistrital.chainofres.view.IIncidentOutput;
import co.edu.udistrital.chainofres.view.IncidentConsoleMenu;
import co.edu.udistrital.chainofres.view.IncidentConsolePresenter;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;

/**
 * Raíz de composición y punto de entrada único del módulo ChainOfRes.
 */
public class Main {

    /**
     * Compone la cadena de responsabilidad, el controlador y la vista,
     * y lanza el menú de consola.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        IncidentHandler stationOperator = new StationOperatorHandler();
        IncidentHandler lineSupervisor = new LineSupervisorHandler();
        IncidentHandler controlCenter = new ControlCenterHandler();
        stationOperator.setNext(lineSupervisor).setNext(controlCenter);

        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();

        IIncidentOutput presenter = new IncidentConsolePresenter(out);
        Client client = new Client(stationOperator, presenter);
        IncidentConsoleMenu menu = new IncidentConsoleMenu(client, in, out);
        menu.start();
    }
}
