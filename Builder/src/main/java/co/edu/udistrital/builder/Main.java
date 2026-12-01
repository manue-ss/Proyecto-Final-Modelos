package co.edu.udistrital.builder;

import co.edu.udistrital.builder.controller.Client;
import co.edu.udistrital.builder.model.DaytimeExpressBuilder;
import co.edu.udistrital.builder.model.NightTrunkBuilder;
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
     * Compone las dependencias del sistema y ejecuta el ciclo interactivo de
     * consola.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();
        try {
            Client client = new Client(
                    new RouteDirector(),
                    out,
                    List.of(new DaytimeExpressBuilder(), new NightTrunkBuilder()));
            BuilderConsoleView view = new BuilderConsoleView(in, out);
            runInteractiveMenu(view, client);
        } finally {
            in.close();
        }
    }

    private static void runInteractiveMenu(BuilderConsoleView view, 
            Client client) {
        String option;
        do {
            option = view.readMainMenuOption();
            switch (option) {
                case BuilderConsoleView.OPTION_BUILD ->
                    buildRoute(view, client);
                case BuilderConsoleView.OPTION_HISTORY ->
                    view.showRouteHistory(client.getBuiltRoutes());
                case BuilderConsoleView.OPTION_EXIT ->
                    view.showExitMessage();
                default ->
                    view.showInvalidOption();
            }
        } while (!BuilderConsoleView.OPTION_EXIT.equals(option));
    }

    private static void buildRoute(BuilderConsoleView view, Client client) {
        var selection = view.captureRouteSelection(
                client.getAvailableProfiles(),
                client.getAvailableTransferPolicies());
        if (selection.isEmpty()) {
            return;
        }
        var route = client.buildExpressRoute(selection.get().profile(), 
                selection.get().request());
        route.ifPresent(view::showItinerary);
    }
}
