package co.edu.udistrital.builder;

import co.edu.udistrital.builder.controller.Client;
import co.edu.udistrital.builder.model.DaytimeExpressBuilder;
import co.edu.udistrital.builder.model.NightTrunkBuilder;
import co.edu.udistrital.builder.model.RouteBuilder;
import co.edu.udistrital.builder.model.RouteDirector;
import co.edu.udistrital.builder.view.BuilderConsoleView;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import java.util.List;

/**
 * Raíz de composición y punto de entrada único del módulo Builder.
 */
public final class Main {

    private Main() {
    }

    /**
     * Compone las dependencias del sistema de despacho expreso e inicia la vista de consola.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();
        try {
            RouteDirector director = new RouteDirector();
            List<RouteBuilder> builders = List.of(
                    new DaytimeExpressBuilder(),
                    new NightTrunkBuilder());
            Client client = new Client(director, out, builders);
            BuilderConsoleView view = new BuilderConsoleView(client, in, out);
            view.start();
        } finally {
            in.close();
        }
    }
}
