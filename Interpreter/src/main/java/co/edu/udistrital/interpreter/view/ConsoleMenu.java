package co.edu.udistrital.interpreter.view;

import co.edu.udistrital.interpreter.controller.Client;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.BooleanSupplier;

/**
 * Interfaz interactiva de consola que captura las entradas del usuario y delega
 * las operaciones de negocio al controlador {@link Client}.
 */
public class ConsoleMenu {

    private static final String OPERATORS_HINT
            = "Operadores permitidos: AND, OR, NOT y paréntesis ( ).";

    private final Client client;
    private final IIn in;
    private final IOut out;
    private final Map<Integer, MenuOption> options;

    /**
     * Construye el menú interactivo de consola con sus dependencias
     * inyectadas.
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
                    "Las dependencias de ConsoleMenu no pueden ser nulas."
            );
        }
        this.client = client;
        this.in = in;
        this.out = out;
        this.options = buildMenuOptions();
    }

    /**
     * Inicia el ciclo interactivo de opciones hasta que el usuario seleccione
     * salir.
     */
    public void start() {
        out.showLine("=======================================================");
        out.showLine("   VALIDADOR DINÁMICO DE ESTACIONES (INTERPRETER)");
        out.showLine("=======================================================");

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
                    running = false;
                }
            }
        } finally {
            in.close();
        }
    }

    private Map<Integer, MenuOption> buildMenuOptions() {
        Map<Integer, MenuOption> menu = new LinkedHashMap<>();
        menu.put(1, MenuOption.of(
                "Consultar política tarifaria activa",
                client::showActivePolicy
        ));
        menu.put(2, MenuOption.of(
                "Actualizar política del validador",
                this::handleUpdatePolicy
        ));
        menu.put(3, MenuOption.of(
                "Registrar contexto de viaje",
                this::handleRegisterTrip
        ));
        menu.put(4, MenuOption.of(
                "Validar viaje registrado por tarjeta",
                this::handleValidateRegisteredTrip
        ));
        menu.put(5, MenuOption.of(
                "Validar todos los viajes registrados",
                client::validateAllRegisteredTrips
        ));
        menu.put(6, MenuOption.of(
                "Validar viaje ad-hoc con política activa",
                this::handleValidateAdHocTrip
        ));
        menu.put(7, MenuOption.of(
                "Interpretar regla booleana personalizada",
                this::handleInterpretCustomRule
        ));
        menu.put(8, MenuOption.of(
                "Listar viajes registrados",
                client::listRegisteredTrips
        ));
        menu.put(0, new MenuOption("Salir", this::handleExit));
        return menu;
    }

    private void printMenu() {
        out.showLine("\nMenú Principal:");
        for (Map.Entry<Integer, MenuOption> entry : options.entrySet()) {
            out.showLine(entry.getKey() + ". " + entry.getValue().label());
        }
        out.show("Seleccione una opción: ");
    }

    private boolean dispatchOption(int option) {
        MenuOption selected = options.get(option);
        if (selected == null) {
            out.showError("Opción inválida: " + option + ".");
            return true;
        }
        return selected.action().getAsBoolean();
    }

    private void handleUpdatePolicy() {
        String policyName = promptLine(
                "Ingrese el nombre de la nueva política tarifaria: "
        );
        out.showLine(OPERATORS_HINT);
        String ruleText = promptLine("Ingrese la regla booleana: ");
        client.updatePolicy(policyName, ruleText);
    }

    private void handleRegisterTrip() {
        TripInput input = promptTripData();
        client.registerTrip(
                input.cardCode(),
                input.stationName(),
                input.fareZone(),
                input.timeSlot(),
                input.dayType()
        );
    }

    private void handleValidateRegisteredTrip() {
        String cardCode = promptLine(
                "Ingrese el código de la tarjeta a validar: "
        );
        client.validateRegisteredTrip(cardCode);
    }

    private void handleValidateAdHocTrip() {
        TripInput input = promptTripData();
        client.validateAdHocTrip(
                input.cardCode(),
                input.stationName(),
                input.fareZone(),
                input.timeSlot(),
                input.dayType()
        );
    }

    private void handleInterpretCustomRule() {
        out.showLine(OPERATORS_HINT);
        String ruleText = promptLine(
                "Ingrese la regla booleana personalizada: "
        );
        TripInput input = promptTripData();
        client.interpretCustomRule(
                ruleText,
                input.cardCode(),
                input.stationName(),
                input.fareZone(),
                input.timeSlot(),
                input.dayType()
        );
    }

    private boolean handleExit() {
        out.showLine("Finalizando programa...");
        return false;
    }

    private TripInput promptTripData() {
        String cardCode = promptLine(
                "Ingrese el código de la tarjeta (ej. TULLAVE-101): "
        );
        String stationName = promptLine(
                "Ingrese el nombre de la estación (ej. Portal Norte): "
        );
        String fareZone = promptLine(
                "Ingrese la zona tarifaria (ej. ZONA_NORTE, ZONA_SUR, "
                + "ZONA_CENTRO): "
        );
        String timeSlot = promptLine(
                "Ingrese la franja horaria (ej. HORA_VALLE, HORA_PICO, "
                + "HORA_NOCTURNA): "
        );
        String dayType = promptLine(
                "Ingrese el tipo de día (ej. DIA_HABIL, DIA_FESTIVO, "
                + "FIN_DE_SEMANA): "
        );
        return new TripInput(
                cardCode, stationName, fareZone, timeSlot, dayType
        );
    }

    private String promptLine(String prompt) {
        out.show(prompt);
        return in.nextLine();
    }

    private record TripInput(
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

    }

    private record MenuOption(String label, BooleanSupplier action) {

        private MenuOption {
            if (label == null || label.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "El enunciado de la opción no puede ser nulo ni "
                        + "vacío."
                );
            }
        }

        private static MenuOption of(String label, Runnable action) {
            return new MenuOption(label, () -> {
                action.run();
                return true;
            });
        }

    }
}
