package co.edu.udistrital.builder.view;

import co.edu.udistrital.builder.controller.Client;
import co.edu.udistrital.builder.model.ExpressRoute;
import co.edu.udistrital.builder.model.TransferPolicy;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Vista interactiva de consola que captura paso a paso los datos de una ruta
 * de despacho expreso e invoca los casos de uso de {@link Client}.
 */
public class BuilderConsoleView {

    private static final String OPTION_BUILD = "1";
    private static final String OPTION_HISTORY = "2";
    private static final String OPTION_EXIT = "0";

    private final Client client;
    private final IIn in;
    private final IOut out;
    private final RouteFormatter formatter;

    /**
     * Construye la vista de consola con sus dependencias de entrada, salida y controlador.
     *
     * @param client controlador de casos de uso
     * @param in abstracción de entrada
     * @param out abstracción de salida
     */
    public BuilderConsoleView(Client client, IIn in, IOut out) {
        this.client = Objects.requireNonNull(client, "El controlador es obligatorio.");
        this.in = Objects.requireNonNull(in, "La entrada es obligatoria.");
        this.out = Objects.requireNonNull(out, "La salida es obligatoria.");
        this.formatter = new RouteFormatter(out);
    }

    /**
     * Inicia el ciclo interactivo del menú de consola.
     */
    public void start() {
        String option;
        do {
            formatter.showMainMenu();
            option = in.nextLine().trim();
            switch (option) {
                case OPTION_BUILD -> handleBuildRoute();
                case OPTION_HISTORY -> formatter.showRouteHistory(client.getBuiltRoutes());
                case OPTION_EXIT -> out.showLine("Finalizando el sistema de despacho expreso.");
                default -> out.showError("Opción inválida. Intente nuevamente.");
            }
        } while (!OPTION_EXIT.equals(option));
    }

    private void handleBuildRoute() {
        String profile = promptProfile();
        if (profile == null) {
            return;
        }
        out.show("Paso 1 - Estación de origen: ");
        String origin = in.nextLine();

        List<String> stops = promptStops();

        out.show("Paso 3 - Estación de destino: ");
        String destination = in.nextLine();

        LocalTime departureTime = promptDepartureTime();
        if (departureTime == null) {
            return;
        }

        Integer frequency = promptFrequency();
        if (frequency == null) {
            return;
        }

        TransferPolicy policy = promptTransferPolicy();
        if (policy == null) {
            return;
        }

        Optional<ExpressRoute> result = client.buildExpressRoute(
                profile,
                origin,
                stops,
                destination,
                departureTime,
                frequency,
                policy);
        result.ifPresent(formatter::showItinerary);
    }

    private String promptProfile() {
        List<String> profiles = client.getAvailableProfiles();
        out.showLine("");
        out.showLine("Seleccione el perfil de despacho:");
        for (int i = 0; i < profiles.size(); i++) {
            out.showLine((i + 1) + ". " + profiles.get(i));
        }
        out.show("Opción: ");
        int index = readPositiveIndex(profiles.size());
        return index < 0 ? null : profiles.get(index);
    }

    private List<String> promptStops() {
        List<String> stops = new ArrayList<>();
        out.showLine("Paso 2 - Paradas intermedias (escriba 'fin' para continuar):");
        while (true) {
            out.show("  Parada intermedia: ");
            String stop = in.nextLine().trim();
            if ("fin".equalsIgnoreCase(stop)) {
                break;
            }
            if (!stop.isEmpty()) {
                stops.add(stop);
            }
        }
        return stops;
    }

    private LocalTime promptDepartureTime() {
        out.show("Paso 4 - Hora de salida (formato HH:mm, ej. 06:30): ");
        String rawTime = in.nextLine().trim();
        try {
            return LocalTime.parse(rawTime);
        } catch (DateTimeParseException e) {
            out.showError("Formato de hora inválido. Use HH:mm (ejemplo 06:30).");
            return null;
        }
    }

    private Integer promptFrequency() {
        out.show("Paso 4b - Frecuencia de despacho en minutos: ");
        String rawFrequency = in.nextLine().trim();
        try {
            return Integer.parseInt(rawFrequency);
        } catch (NumberFormatException e) {
            out.showError("La frecuencia debe ser un número entero válido.");
            return null;
        }
    }

    private TransferPolicy promptTransferPolicy() {
        List<TransferPolicy> policies = client.getAvailableTransferPolicies();
        out.showLine("Paso 5 - Seleccione la política de transbordo:");
        for (int i = 0; i < policies.size(); i++) {
            out.showLine((i + 1) + ". " + policies.get(i).getDescription());
        }
        out.show("Opción: ");
        int index = readPositiveIndex(policies.size());
        return index < 0 ? null : policies.get(index);
    }

    private int readPositiveIndex(int size) {
        String raw = in.nextLine().trim();
        try {
            int choice = Integer.parseInt(raw);
            if (choice < 1 || choice > size) {
                out.showError("Selección fuera de rango.");
                return -1;
            }
            return choice - 1;
        } catch (NumberFormatException e) {
            out.showError("Debe ingresar un número entero válido.");
            return -1;
        }
    }
}
