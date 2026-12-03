package co.edu.udistrital.singleton;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.singleton.controller.Client;
import co.edu.udistrital.singleton.model.ClockConfig;
import co.edu.udistrital.singleton.model.IOperationalClock;
import co.edu.udistrital.singleton.model.OperationalClock;
import co.edu.udistrital.singleton.view.ConsoleClockView;
import co.edu.udistrital.singleton.view.ConsoleMenu;
import co.edu.udistrital.singleton.view.IClockView;

/**
 * Raíz de composición y punto de entrada único del módulo Singleton. Carga la
 * configuración externa, inicializa la instancia única del reloj operativo,
 * inicia su hilo de avance automático y lanza el menú de consola.
 */
public class Main {

    /**
     * Inicia la aplicación de control horario del sistema de transporte
     * público.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();

        ClockConfig config = new ConfigLoader().load();
        IOperationalClock clock = OperationalClock.getInstance();
        clock.configure(config);
        clock.startAutoAdvance();

        IClockView view = new ConsoleClockView(out);
        Client client = new Client(clock, view);

        ConsoleMenu menu = new ConsoleMenu(in, out, client);
        try {
            menu.start();
        } finally {
            clock.stopAutoAdvance();
            in.close();
        }
    }
}
