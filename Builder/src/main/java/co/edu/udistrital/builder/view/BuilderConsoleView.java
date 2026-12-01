package co.edu.udistrital.builder.view;

import co.edu.udistrital.builder.model.DispatchRequest;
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
 * Vista de consola encargada de mostrar menús, capturar entradas paso a paso
 * mediante {@link IIn}/{@link IOut} y presentar los itinerarios construidos.
 */
public class BuilderConsoleView {

    public static final String OPTION_BUILD = "1";
    public static final String OPTION_HISTORY = "2";
    public static final String OPTION_EXIT = "0";

    /**
     * Selección capturada desde consola con el perfil y la solicitud de
     * despacho.
     *
     * @param profile perfil seleccionado
     * @param request solicitud de despacho capturada
     */
    public record RouteSelection(String profile, DispatchRequest request) {

    }

    private final IIn in;
    private final IOut out;
    private final RouteFormatter formatter;

    /**
     * Construye la vista de consola con sus dependencias de entrada y salida.
     *
     * @param in  abstracción de entrada
     * @param out abstracción de salida
     */
    public BuilderConsoleView(IIn in, IOut out) {
        this.in = Objects.requireNonNull(in, "La entrada es obligatoria.");
        this.out = Objects.requireNonNull(out, "La salida es obligatoria.");
        this.formatter = new RouteFormatter(out);
    }

    /**
     * Muestra el menú principal y retorna la opción ingresada por el usuario.
     *
     * @return opción seleccionada sin espacios laterales
     */
    public String readMainMenuOption() {
        formatter.showMainMenu();
        return in.nextLine().trim();
    }

    /**
     * Captura paso a paso los datos necesarios para construir una ruta de
     * despacho.
     *
     * @param profiles perfiles disponibles
     * @param policies políticas de transbordo disponibles
     *
     * @return selección capturada si el formato de entrada es válido, o vacío
     *         en caso contrario
     */
    public Optional<RouteSelection> captureRouteSelection(List<String> profiles, 
            List<TransferPolicy> policies) {
        String profile = promptProfile(profiles);
        
        if (profile == null) {
            return Optional.empty();
        }
        out.show("Paso 1 - Estación de origen: ");
        String origin = in.nextLine();

        List<String> stops = promptStops();

        out.show("Paso 3 - Estación de destino: ");
        String destination = in.nextLine();

        LocalTime departureTime = promptDepartureTime();
        if (departureTime == null) {
            return Optional.empty();
        }

        Integer frequency = promptFrequency();
        if (frequency == null) {
            return Optional.empty();
        }

        TransferPolicy policy = promptTransferPolicy(policies);
        if (policy == null) {
            return Optional.empty();
        }

        DispatchRequest request = new DispatchRequest(
                origin,
                stops,
                destination,
                departureTime,
                frequency,
                policy);
        return Optional.of(new RouteSelection(profile, request));
    }

    /**
     * Muestra el itinerario de una ruta construida.
     *
     * @param route ruta a visualizar
     */
    public void showItinerary(ExpressRoute route) {
        formatter.showItinerary(route);
    }

    /**
     * Muestra el historial de rutas construidas en la sesión.
     *
     * @param routes lista de rutas construidas
     */
    public void showRouteHistory(List<ExpressRoute> routes) {
        formatter.showRouteHistory(routes);
    }

    /**
     * Muestra el mensaje de cierre del sistema.
     */
    public void showExitMessage() {
        formatter.showExitMessage();
    }

    /**
     * Muestra el mensaje de opción inválida.
     */
    public void showInvalidOption() {
        formatter.showInvalidOption();
    }

    private String promptProfile(List<String> profiles) {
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
        }
        catch (DateTimeParseException e) {
            out.showError("Formato de hora inválido. Use HH:mm (ejemplo 06:30).");
            return null;
        }
    }

    private Integer promptFrequency() {
        out.show("Paso 4b - Frecuencia de despacho en minutos: ");
        String rawFrequency = in.nextLine().trim();
        try {
            return Integer.parseInt(rawFrequency);
        }
        catch (NumberFormatException e) {
            out.showError("La frecuencia debe ser un número entero válido.");
            return null;
        }
    }

    private TransferPolicy promptTransferPolicy(List<TransferPolicy> policies) {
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
        }
        catch (NumberFormatException e) {
            out.showError("Debe ingresar un número entero válido.");
            return -1;
        }
    }
}
