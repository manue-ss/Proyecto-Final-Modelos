package co.edu.udistrital.singleton;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.singleton.controller.Client;
import co.edu.udistrital.singleton.model.IOperationalClock;
import co.edu.udistrital.singleton.model.OperationalClock;
import co.edu.udistrital.singleton.view.ConsoleClockView;
import co.edu.udistrital.singleton.view.ConsoleMenu;
import co.edu.udistrital.singleton.view.IClockView;

/**
 * Raíz de composición y punto de entrada único del módulo Singleton.
 * Obtiene la instancia única del reloj operativo, ensambla las dependencias e inicia el menú de consola.
 */
public class Main {

    /**
     * Inicia la aplicación de control horario del sistema de transporte público.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();

        IOperationalClock clock = OperationalClock.getInstance();
        IClockView view = new ConsoleClockView(out);
        Client client = new Client(clock, view);

        ConsoleMenu menu = new ConsoleMenu(in, out, client);
        try {
            menu.start();
        } finally {
            in.close();
        }
    }
}
