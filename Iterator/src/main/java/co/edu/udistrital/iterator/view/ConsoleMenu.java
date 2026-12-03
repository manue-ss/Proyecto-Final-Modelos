package co.edu.udistrital.iterator.view;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.iterator.controller.Client;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.SequencedMap;
import java.util.function.BooleanSupplier;

/**
 * Menú interactivo de consola que captura entradas con {@link IIn} y delega
 * cada caso de uso al controlador {@link Client}.
 */
public class ConsoleMenu {

    private final Client client;
    private final IIn in;
    private final IOut out;
    private final SequencedMap<Integer, MenuOption> menuOptions;

    /**
     * Construye el menú de consola con el controlador y las abstracciones I/O.
     *
     * @param client controlador de casos de uso
     * @param in     abstracción de entrada
     * @param out    abstracción de salida
     *
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public ConsoleMenu(Client client, IIn in, IOut out) {
        if (client == null || in == null || out == null) {
            throw new IllegalArgumentException(
                    "El controlador y los canales de entrada/salida "
                    + "son obligatorios.");
        }
        this.client = client;
        this.in = in;
        this.out = out;
        this.menuOptions = buildMenuOptions();
    }

    /**
     * Ejecuta el ciclo principal del menú hasta que el usuario elija salir.
     */
    public void start() {
        boolean running = true;
        try {
            while (running) {
                printMenu();
                try {
                    int option = in.nextInt();
                    running = dispatchOption(option);
                }
                catch (IllegalArgumentException e) {
                    out.showError(e.getMessage());
                }
                catch (NoSuchElementException e) {
                    out.showLine(
                            "Entrada finalizada. "
                            + "Saliendo del sistema de itinerarios.");
                    running = false;
                }
            }
        }
        finally {
            in.close();
        }
    }

    private SequencedMap<Integer, MenuOption> buildMenuOptions() {
        SequencedMap<Integer, MenuOption> options = new LinkedHashMap<>();

        options.put(1, MenuOption.of(
                "Registrar parada en el corredor",
                this::handleAddStop));

        options.put(2, MenuOption.of(
                "Iniciar/Reiniciar recorrido general (Todas las paradas)",
                client::startAllStopsTraversal));

        options.put(3, MenuOption.of(
                "Siguiente parada (Recorrido general)",
                client::nextAllStop));

        options.put(4, MenuOption.of(
                "Iniciar/Reiniciar recorrido asistencia "
                + "(Solo accesibles PMR)",
                client::startAccessibleStopsTraversal));

        options.put(5, MenuOption.of(
                "Siguiente parada (Recorrido accesible PMR)",
                client::nextAccessibleStop));

        options.put(6, MenuOption.of(
                "Consultar estado del itinerario y cursores",
                client::showItineraryStatus));

        options.put(0, new MenuOption("Salir", this::handleExit));

        return Collections.unmodifiableSequencedMap(options);
    }

    private void printMenu() {
        out.showLine("");
        out.showLine(
                "=== Sistema de Transporte Público - "
                + "Itinerario de Paradas (Iterator) ===");

        menuOptions.forEach((number, option)
                -> out.showLine("%d. %s".formatted(number, option.header())));

        out.show("Seleccione una opción: ");
    }

    private boolean dispatchOption(int optionNumber) {
        MenuOption selected = menuOptions.get(optionNumber);
        if (selected == null) {
            out.showError("Opción no válida. Intente nuevamente.");
            return true;
        }
        return selected.action().getAsBoolean();
    }

    private void handleAddStop() {
        out.show("Código de la parada: ");
        String code = in.nextLine();

        out.show("Nombre de la parada: ");
        String name = in.nextLine();

        out.show("Zona o sector: ");
        String zone = in.nextLine();

        boolean accessible = readYesNo("¿Es accesible para PMR? (s/n): ");
        client.addStop(code, name, zone, accessible);
    }

    private boolean readYesNo(String prompt) {
        out.show(prompt);
        String raw = in.nextLine();
        if (raw == null) {
            throw new IllegalArgumentException(
                    "Respuesta inválida. Ingrese 's' para sí o 'n' para no.");
        }
        String answer = raw.strip().toLowerCase(Locale.ROOT);
        if ("s".equals(answer) || "si".equals(answer) || "sí".equals(answer)) {
            return true;
        }
        if ("n".equals(answer) || "no".equals(answer)) {
            return false;
        }
        throw new IllegalArgumentException(
                "Respuesta inválida. Ingrese 's' para sí o 'n' para no.");
    }

    private boolean handleExit() {
        out.showLine("Saliendo del sistema de itinerarios.");
        return false;
    }

    private record MenuOption(String header, BooleanSupplier action) {

        private MenuOption {
            if (header == null || header.isBlank()) {
                throw new IllegalArgumentException(
                        "El encabezado de la opción es obligatorio.");
            }
            if (action == null) {
                throw new IllegalArgumentException(
                        "La acción de la opción es obligatoria.");
            }
        }

        private static MenuOption of(String header, Runnable action) {
            if (action == null) {
                throw new IllegalArgumentException(
                        "La acción de la opción es obligatoria.");
            }
            return new MenuOption(header, () -> {
                action.run();
                return true;
            });
        }
    }
}
