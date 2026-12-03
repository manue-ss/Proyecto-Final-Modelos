package co.edu.udistrital.visitor.view;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.visitor.controller.Client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.BooleanSupplier;

/**
 * Interfaz de usuario por consola que captura las entradas del operador y
 * delega cada caso de uso exclusivamente al controlador {@link Client}.
 */
public class VisitorConsoleMenu {

    private record MenuOption(String label, BooleanSupplier action) {

        private MenuOption {
            if (label == null || label.isBlank()) {
                throw new IllegalArgumentException(
                        "El enunciado de la opción no puede ser nulo ni "
                        + "vacío.");
            }
            if (action == null) {
                throw new IllegalArgumentException(
                        "La acción de la opción no puede ser nula.");
            }
        }

        private static MenuOption of(
                String label, Runnable action) {
            if (action == null) {
                throw new IllegalArgumentException(
                        "La acción de la opción no puede ser nula.");
            }
            return new MenuOption(label, () -> {
                action.run();
                return true;
            });
        }
    }

    @FunctionalInterface
    private interface VehicleRegistrar {

        void register(
                String plate,
                double tankCapacity,
                double currentFuel,
                String wheelName);
    }

    private record VehicleTypeOption(
            String code, String label, VehicleRegistrar registrar) {

        private VehicleTypeOption {
            if (code == null || code.isBlank()
                    || label == null || label.isBlank()
                    || registrar == null) {
                throw new IllegalArgumentException(
                        "La opción de tipo de vehículo requiere código, "
                        + "etiqueta y registrador válidos.");
            }
        }
    }

    private final Client client;
    private final IIn in;
    private final IOut out;
    private final Map<Integer, MenuOption> mainMenuOptions;
    private final Map<Integer, VehicleTypeOption> vehicleTypeOptions;

    /**
     * Construye el menú interactivo inyectando el controlador y las primitivas
     * de E/S.
     *
     * @param client controlador de caja negra
     * @param in     abstracción de entrada
     * @param out    abstracción de salida
     */
    public VisitorConsoleMenu(Client client, IIn in, IOut out) {
        if (client == null || in == null || out == null) {
            throw new IllegalArgumentException(
                    "Las dependencias de VisitorConsoleMenu no pueden ser "
                    + "nulas.");
        }
        this.client = client;
        this.in = in;
        this.out = out;
        this.mainMenuOptions = buildMainMenuOptions();
        this.vehicleTypeOptions = buildVehicleTypeOptions();
    }

    /**
     * Inicia el ciclo interactivo del menú principal y libera la entrada al
     * finalizar.
     */
    public void start() {
        out.showLine("=======================================================");
        out.showLine("   ESTACIÓN DE SERVICIO Y TALLER MECÁNICO (VISITOR)");
        out.showLine("=======================================================");

        boolean running = true;
        try {
            while (running) {
                try {
                    printMenu();
                    int option = readInt("Seleccione una opción: ");
                    MenuOption selected = mainMenuOptions.get(option);
                    if (selected == null) {
                        out.showError("Opción fuera de rango.");
                    } else {
                        running = selected.action().getAsBoolean();
                    }
                }
                catch (NoSuchElementException e) {
                    out.showLine("Entrada finalizada. Cerrando menú...");
                    running = false;
                }
                catch (IllegalArgumentException | IllegalStateException e) {
                    out.showError(e.getMessage());
                }
            }
        } finally {
            in.close();
        }
    }

    private Map<Integer, MenuOption> buildMainMenuOptions() {
        Map<Integer, MenuOption> options = new LinkedHashMap<>();
        options.put(1, MenuOption.of(
                "Registrar un nuevo vehículo (Bus, Uber o Motocicleta)",
                this::handleRegisterVehicle));
        options.put(2, MenuOption.of(
                "Atender vehículo en Estación de Servicio (por placa)",
                () -> handleSingleService(true)));
        options.put(3, MenuOption.of(
                "Atender vehículo en Taller Mecánico (por placa)",
                () -> handleSingleService(false)));
        options.put(4, MenuOption.of(
                "Atender toda la flota en Estación de Servicio",
                () -> handleFleetService(true)));
        options.put(5, MenuOption.of(
                "Atender toda la flota en Taller Mecánico",
                () -> handleFleetService(false)));
        options.put(6, MenuOption.of(
                "Consultar vehículos registrados", client::displayFleet));
        options.put(7, MenuOption.of(
                "Registrar nuevo tipo de llanta en el taller",
                this::handleRegisterWheel));
        options.put(0, new MenuOption(
                "Salir", () -> {
                    out.showLine("Finalizando programa...");
                    return false;
                }));
        return Collections.unmodifiableMap(options);
    }

    private Map<Integer, VehicleTypeOption> buildVehicleTypeOptions() {
        Map<Integer, VehicleTypeOption> options = new LinkedHashMap<>();
        options.put(1, new VehicleTypeOption(
                "BUS", "Bus", this::registerBusWithDetails));
        options.put(2, new VehicleTypeOption(
                "UBER", "Uber", this::registerUberWithDetails));
        options.put(3, new VehicleTypeOption(
                "MOTORCYCLE", "Motocicleta",
                this::registerMotorcycleWithDetails));
        return Collections.unmodifiableMap(options);
    }

    private void printMenu() {
        out.showLine("\nMenú Principal:");
        mainMenuOptions.forEach(
                (key, option) -> out.showLine(key + ". " + option.label()));
    }

    private void handleRegisterVehicle() {
        VehicleTypeOption selectedType = selectVehicleType();

        String plate = readNonBlankText("Ingrese la placa: ");
        if (client.existsVehicle(plate)) {
            out.showError("Ya existe un vehículo registrado con esa placa.");
            return;
        }

        double tankCapacity = readPositiveDouble(
                "Ingrese la capacidad del tanque (galones): ");
        double currentFuel = readDoubleInRange(
                "Ingrese el combustible actual (galones): ",
                0.0,
                tankCapacity);
        String selectedWheel = selectWheelName(selectedType.code());

        selectedType.registrar().register(
                plate, tankCapacity, currentFuel, selectedWheel);
    }

    private void registerBusWithDetails(
            String plate,
            double tankCapacity,
            double currentFuel,
            String wheelName) {

        boolean articulated = readYesNo("¿Es un bus articulado? (S/N): ");
        int wornWheels = readNonNegativeInt(
                "Ingrese la cantidad de ruedas desgastadas: ");
        client.registerBus(
                plate, tankCapacity, currentFuel,
                wornWheels, wheelName, articulated);
    }

    private void registerUberWithDetails(
            String plate,
            double tankCapacity,
            double currentFuel,
            String wheelName) {

        boolean hybrid = readYesNo(
                "¿Cuenta con motorización híbrida? (S/N): ");
        int wornWheels = readNonNegativeInt(
                "Ingrese la cantidad de ruedas desgastadas: ");
        client.registerUber(
                plate, tankCapacity, currentFuel,
                wornWheels, wheelName, hybrid);
    }

    private void registerMotorcycleWithDetails(
            String plate,
            double tankCapacity,
            double currentFuel,
            String wheelName) {

        int displacementCc = readPositiveInt(
                "Ingrese el cilindraje en cc (ej. 250): ");
        int wornWheels = readNonNegativeInt(
                "Ingrese la cantidad de ruedas desgastadas: ");
        client.registerMotorcycle(
                plate, tankCapacity, currentFuel,
                wornWheels, wheelName, displacementCc);
    }

    private void handleSingleService(boolean gasStation) {
        if (!client.hasRegisteredVehicles()) {
            out.showError("No hay vehículos registrados en la flota.");
            return;
        }
        String plate = readNonBlankText("Ingrese la placa del vehículo: ");
        if (gasStation) {
            client.serviceVehicleAtGasStation(plate);
        } else {
            client.serviceVehicleAtWorkshop(plate);
        }
    }

    private void handleFleetService(boolean gasStation) {
        if (!client.hasRegisteredVehicles()) {
            out.showError("No hay vehículos registrados en la flota.");
            return;
        }
        if (gasStation) {
            client.serviceFleetAtGasStation();
        } else {
            client.serviceFleetAtWorkshop();
        }
    }

    private void handleRegisterWheel() {
        VehicleTypeOption selectedType = selectVehicleType();
        String wheelName = readNonBlankText(
                "Ingrese el nombre o referencia de la nueva llanta: ");
        double unitPrice = readPositiveDouble(
                "Ingrese el precio unitario de la llanta: ");
        client.registerWheelOption(selectedType.code(), wheelName, unitPrice);
    }

    private VehicleTypeOption selectVehicleType() {
        out.showLine("\nTipo de vehículo:");
        vehicleTypeOptions.forEach(
                (key, option) -> out.showLine(key + ". " + option.label()));
        int choice = readInt("Seleccione tipo: ");
        VehicleTypeOption selected = vehicleTypeOptions.get(choice);
        if (selected == null) {
            throw new IllegalArgumentException(
                    "Tipo de vehículo fuera de rango.");
        }
        return selected;
    }

    private String selectWheelName(String typeCode) {
        List<String> names = client.listWheelNames(typeCode);
        if (names.isEmpty()) {
            throw new IllegalStateException(
                    "No existen llantas registradas para el tipo "
                    + "seleccionado.");
        }
        client.displayWheelOptions(typeCode);
        int choice = readIntInRange(
                "Seleccione la llanta (1 - " + names.size() + "): ",
                1,
                names.size());
        return names.get(choice - 1);
    }

    private int readInt(String prompt) {
        out.show(prompt);
        return in.nextInt();
    }

    private String readNonBlankText(String prompt) {
        out.show(prompt);
        String text = in.nextLine();
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "El valor ingresado no puede estar vacío.");
        }
        return text.strip();
    }

    private int readIntInRange(String prompt, int min, int max) {
        out.show(prompt);
        int value = in.nextInt();
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                    "El valor debe estar entre " + min + " y " + max + ".");
        }
        return value;
    }

    private int readNonNegativeInt(String prompt) {
        out.show(prompt);
        int value = in.nextInt();
        if (value < 0) {
            throw new IllegalArgumentException(
                    "El valor entero no puede ser negativo.");
        }
        return value;
    }

    private int readPositiveInt(String prompt) {
        out.show(prompt);
        int value = in.nextInt();
        if (value <= 0) {
            throw new IllegalArgumentException(
                    "El valor entero debe ser mayor que cero.");
        }
        return value;
    }

    private double readPositiveDouble(String prompt) {
        out.show(prompt);
        double value = in.nextDouble();
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(
                    "El valor decimal debe ser finito y mayor que cero.");
        }
        return value;
    }

    private double readDoubleInRange(String prompt, double min, double max) {
        out.show(prompt);
        double value = in.nextDouble();
        if (!Double.isFinite(value) || value < min || value > max) {
            throw new IllegalArgumentException(
                    "El valor decimal debe estar entre "
                    + min + " y " + max + ".");
        }
        return value;
    }

    private boolean readYesNo(String prompt) {
        String response = readNonBlankText(prompt).toUpperCase(Locale.ROOT);
        if ("S".equals(response)
                || "SI".equals(response)
                || "SÍ".equals(response)) {
            return true;
        }
        if ("N".equals(response) || "NO".equals(response)) {
            return false;
        }
        throw new IllegalArgumentException(
                "Respuesta inválida. Ingrese S o N.");
    }
}
