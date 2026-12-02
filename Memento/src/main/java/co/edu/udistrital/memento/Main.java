package co.edu.udistrital.memento;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.memento.controller.Client;
import co.edu.udistrital.memento.controller.IShiftController;
import co.edu.udistrital.memento.model.IShiftHistory;
import co.edu.udistrital.memento.model.IShiftPlanner;
import co.edu.udistrital.memento.model.ShiftHistory;
import co.edu.udistrital.memento.model.ShiftPlanner;
import co.edu.udistrital.memento.view.ConsoleShiftMenu;
import co.edu.udistrital.memento.view.ConsoleShiftOutput;
import co.edu.udistrital.memento.view.IShiftOutput;

/**
 * Raíz de composición y punto de entrada único del módulo Memento.
 */
public class Main {

    /**
     * Compone las dependencias del patrón Memento y lanza el menú de consola.
     */
    public static void main(String[] args) {
        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();
        try {
            IShiftOutput shiftOutput = new ConsoleShiftOutput(out);
            IShiftPlanner planner = new ShiftPlanner();
            IShiftHistory history = new ShiftHistory();
            IShiftController controller
                    = new Client(planner, history, shiftOutput);
            ConsoleShiftMenu menu = new ConsoleShiftMenu(controller, in, out);
            menu.start();
        } finally {
            in.close();
        }
    }
}
