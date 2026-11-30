package co.edu.udistrital.decorator.view;

import co.edu.udistrital.decorator.controller.Client;
import co.edu.udistrital.decorator.model.TripAddon;
import co.edu.udistrital.decorator.model.TripBreakdown;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import java.util.Objects;
import java.util.Optional;

/**
 * Menú interactivo de consola que captura las entradas del usuario mediante
 * {@code CommonIO} y delega todas las operaciones en {@link Client}.
 */
public class TripConsoleMenu {

    private static final int OPTION_START_DEFAULT = 1;
    private static final int OPTION_START_CUSTOM = 2;
    private static final int OPTION_TOGGLE_TRANSFER = 3;
    private static final int OPTION_TOGGLE_LUGGAGE = 4;
    private static final int OPTION_TOGGLE_NIGHT = 5;
    private static final int OPTION_CLEAR_ADDONS = 6;
    private static final int OPTION_SHOW_RATES = 7;
    private static final int OPTION_SHOW_BREAKDOWN = 8;
    private static final int OPTION_EXIT = 0;

    private final Client client;
    private final IIn in;
    private final IOut out;

    /**
     * Construye el menú de consola conectando el controlador y los medios de I/O.
     *
     * @param client controlador de casos de uso
     * @param in abstracción de entrada
     * @param out abstracción de salida
     */
    public TripConsoleMenu(Client client, IIn in, IOut out) {
        this.client = Objects.requireNonNull(client, "El controlador no puede ser nulo.");
        this.in = Objects.requireNonNull(in, "La entrada IIn no puede ser nula.");
        this.out = Objects.requireNonNull(out, "La salida IOut no puede ser nula.");
    }

    /**
     * Ejecuta el ciclo interactivo del menú hasta que el usuario decida salir.
     */
    public void start() {
        boolean running = true;
        out.showLine("=== Calculadora de Tarifa Urbana (Patrón Decorator) ===");
        client.showTariffRates();
        while (running) {
            printMenu();
            int option = readIntOption("Seleccione una opción: ");
            switch (option) {
                case OPTION_START_DEFAULT -> handleStartDefaultTrip();
                case OPTION_START_CUSTOM -> handleStartCustomTrip();
                case OPTION_TOGGLE_TRANSFER -> client.toggleAddon(TripAddon.TRANSFER);
                case OPTION_TOGGLE_LUGGAGE -> client.toggleAddon(TripAddon.LUGGAGE);
                case OPTION_TOGGLE_NIGHT -> client.toggleAddon(TripAddon.NIGHT_SERVICE);
                case OPTION_CLEAR_ADDONS -> client.clearAddons();
                case OPTION_SHOW_RATES -> client.showTariffRates();
                case OPTION_SHOW_BREAKDOWN -> client.showCurrentBreakdown();
                case OPTION_EXIT -> {
                    out.showLine("Saliendo del sistema de cálculo tarifario.");
                    running = false;
                }
                default -> out.showError("Opción inválida. Intente nuevamente.");
            }
        }
    }

    private void printMenu() {
        Optional<TripBreakdown> current = client.getCurrentBreakdown();
        out.showLine("");
        out.showLine("--- Menú de Trayecto Urbano ---");
        out.showLine("1. Iniciar viaje con tarifa base por defecto");
        out.showLine("2. Iniciar viaje con tarifa base personalizada");
        out.showLine("3. [" + mark(current, TripAddon.TRANSFER) + "] Activar/desactivar Transbordo integrado");
        out.showLine("4. [" + mark(current, TripAddon.LUGGAGE) + "] Activar/desactivar Equipaje en ruta troncal/aeropuerto");
        out.showLine("5. [" + mark(current, TripAddon.NIGHT_SERVICE) + "] Activar/desactivar Servicio nocturno");
        out.showLine("6. Limpiar todos los adicionales");
        out.showLine("7. Consultar tarifas vigentes");
        out.showLine("8. Ver desglose actual del viaje");
        out.showLine("0. Salir");
    }

    private String mark(Optional<TripBreakdown> current, TripAddon addon) {
        if (current.isPresent() && current.get().activeAddons().contains(addon)) {
            return "X";
        }
        return " ";
    }

    private void handleStartDefaultTrip() {
        out.show("Ingrese el nombre o código de la ruta (ej. B12 Troncal): ");
        String route = in.nextLine();
        client.startDefaultTrip(route);
    }

    private void handleStartCustomTrip() {
        out.show("Ingrese el nombre o código de la ruta (ej. K86 Aeropuerto): ");
        String route = in.nextLine();
        double fare = readDoubleValue("Ingrese la tarifa base del viaje: ");
        client.startTrip(route, fare);
    }

    private int readIntOption(String prompt) {
        while (true) {
            out.show(prompt);
            try {
                return in.nextInt();
            } catch (RuntimeException ex) {
                out.showError("Entrada inválida: ingrese un número entero.");
            }
        }
    }

    private double readDoubleValue(String prompt) {
        while (true) {
            out.show(prompt);
            try {
                return in.nextDouble();
            } catch (RuntimeException ex) {
                out.showError("Entrada inválida: ingrese un valor numérico.");
            }
        }
    }
}
