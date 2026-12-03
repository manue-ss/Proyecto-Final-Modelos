package co.edu.udistrital.decorator.view;

import co.edu.udistrital.decorator.controller.Client;
import co.edu.udistrital.decorator.controller.TripSummary;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import java.util.Collections;
import java.util.InputMismatchException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Menú interactivo de consola que captura las entradas del usuario mediante
 * {@code CommonIO} y despacha las opciones hacia {@link Client} mediante un
 * mapa de acciones.
 */
public class TripConsoleMenu {

    private final Client client;
    private final IIn in;
    private final IOut out;
    private final Map<Integer, MenuOption> options;
    private boolean running;

    /**
     * Construye el menú de consola conectando el controlador y los medios de
     * I/O.
     *
     * @param client controlador de casos de uso
     * @param in     abstracción de entrada
     * @param out    abstracción de salida
     *
     * @throws NullPointerException si {@code client}, {@code in} o {@code out}
     *                              es nulo
     */
    public TripConsoleMenu(Client client, IIn in, IOut out) {
        this.client = Objects.requireNonNull(
                client,
                "El controlador no puede ser nulo."
        );
        this.in = Objects.requireNonNull(
                in,
                "La entrada IIn no puede ser nula."
        );
        this.out = Objects.requireNonNull(
                out,
                "La salida IOut no puede ser nula."
        );
        this.options = createOptions();
    }

    /**
     * Ejecuta el ciclo interactivo del menú hasta que el usuario decida salir.
     */
    public void start() {
        running = true;
        out.showLine(
                "=== Calculadora de Tarifa Urbana (Patrón Decorator) ==="
        );
        client.showTariffRates();

        while (running) {
            printMenu();
            int option = readIntOption("Seleccione una opción: ");
            dispatchOption(option);
        }
    }

    private void dispatchOption(int option) {
        MenuOption selected = options.get(option);
        if (selected == null) {
            out.showError("Opción inválida. Intente nuevamente.");
            return;
        }
        selected.action().run();
    }

    private Map<Integer, MenuOption> createOptions() {
        Map<Integer, MenuOption> map = new LinkedHashMap<>();

        map.put(1, staticOption(
                "Iniciar viaje con tarifa base por defecto",
                this::handleStartDefaultTrip
        ));
        map.put(2, staticOption(
                "Iniciar viaje con tarifa base personalizada",
                this::handleStartCustomTrip
        ));
        map.put(3, toggleOption(
                client.getTransferLabel(),
                client::toggleTransfer
        ));
        map.put(4, toggleOption(
                client.getLuggageLabel(),
                client::toggleLuggage
        ));
        map.put(5, toggleOption(
                client.getNightServiceLabel(),
                client::toggleNightService
        ));
        map.put(6, staticOption(
                "Limpiar todas las adiciones",
                client::clearAddons
        ));
        map.put(7, staticOption(
                "Consultar tarifas vigentes",
                client::showTariffRates
        ));
        map.put(8, staticOption(
                "Ver viaje actual",
                client::showCurrentBreakdown
        ));
        map.put(0, staticOption(
                "Salir",
                this::handleExit
        ));

        return Collections.unmodifiableMap(map);
    }

    private MenuOption staticOption(String label, Runnable action) {
        return new MenuOption(ignored -> label, action);
    }

    private MenuOption toggleOption(String addonLabel, Runnable action) {
        return new MenuOption(
                current -> toggleLabel(current, addonLabel),
                action
        );
    }

    private void printMenu() {
        Optional<TripSummary> current = client.getCurrentSummary();
        out.showLine("");
        out.showLine("--- Menú de Trayecto Urbano ---");
        for (Map.Entry<Integer, MenuOption> entry : options.entrySet()) {
            String text = entry.getValue().label().apply(current);
            out.showLine(entry.getKey() + ". " + text);
        }
    }

    private String toggleLabel(Optional<TripSummary> current, String label) {
        boolean active;
        if (current.isPresent()) {
            TripSummary summary = current.get();
            active = summary.hasAddon(label);
        } else {
            active = false;
        }

        String mark = active ? "X" : " ";
        return "[" + mark + "] Activar/desactivar " + label;
    }

    private void handleStartDefaultTrip() {
        out.show(
                "Ingrese el nombre o código de la ruta (ej. B12 Troncal): "
        );
        client.startDefaultTrip(in.nextLine());
    }

    private void handleStartCustomTrip() {
        out.show(
                "Ingrese el nombre o código de la ruta (ej. K86 Aeropuerto): "
        );
        String route = in.nextLine();
        double fare = readDoubleValue("Ingrese la tarifa base del viaje: ");
        client.startTrip(route, fare);
    }

    private void handleExit() {
        out.showLine("Saliendo del sistema de cálculo tarifario.");
        running = false;
    }

    private int readIntOption(String prompt) {
        while (true) {
            out.show(prompt);
            try {
                return in.nextInt();
            }
            catch (InputMismatchException | NumberFormatException ex) {
                out.showError("Entrada inválida: ingrese un número entero.");
            }
        }
    }

    private double readDoubleValue(String prompt) {
        while (true) {
            out.show(prompt);
            try {
                return in.nextDouble();
            }
            catch (InputMismatchException | NumberFormatException ex) {
                out.showError("Entrada inválida: ingrese un valor numérico.");
            }
        }
    }

    private record MenuOption(
            Function<Optional<TripSummary>, String> label,
            Runnable action) {

    }
}
