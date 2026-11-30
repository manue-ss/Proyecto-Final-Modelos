package co.edu.udistrital.bridge;

import co.edu.udistrital.bridge.controller.Client;
import co.edu.udistrital.bridge.model.AudioChannel;
import co.edu.udistrital.bridge.model.BroadcastChannel;
import co.edu.udistrital.bridge.model.LedDisplayChannel;
import co.edu.udistrital.bridge.model.MobilePushChannel;
import co.edu.udistrital.bridge.view.AlertConsolePresenter;
import co.edu.udistrital.bridge.view.BridgeConsoleView;
import co.edu.udistrital.bridge.view.IAlertOutput;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import java.util.List;

/**
 * Raíz de composición y punto de entrada único del módulo Bridge.
 */
public class Main {

    /**
     * Compone las dependencias del patrón Bridge y lanza la interfaz de consola.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();

        IAlertOutput presenter = new AlertConsolePresenter(out);
        List<BroadcastChannel> channels = List.of(
                new LedDisplayChannel(),
                new AudioChannel(),
                new MobilePushChannel()
        );

        Client client = new Client(presenter, channels);
        BridgeConsoleView view = new BridgeConsoleView(client, in, out);
        view.start();
    }
}
