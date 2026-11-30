package co.edu.udistrital.flyweight.view;

import co.edu.udistrital.flyweight.controller.Client;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;

/**
 * Interfaz de usuario por consola que captura las entradas del operador
 * mediante {@link IIn}/{@link IOut} y delega los casos de uso en {@link Client}.
 */
public class ConsoleMenu {

    private static final int OPTION_REGISTER_WITH_TYPE = 1;
    private static final int OPTION_REGISTER_EXISTING_TYPE = 2;
    private static final int OPTION_REGISTER_BATCH = 3;
    private static final int OPTION_UPDATE_POSITION = 4;
    private static final int OPTION_LIST_STOPS = 5;
    private static final int OPTION_LIST_TYPES = 6;
    private static final int OPTION_MEMORY_REPORT = 7;
    private static final int OPTION_EXIT = 0;

    private final Client client;
    private final IIn in;
    private final IOut out;

    /**
     * Construye el menú interactivo de consola.
     *
     * @param client controlador de casos de uso
     * @param in abstracción de entrada
     * @param out abstracción de salida
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public ConsoleMenu(Client client, IIn in, IOut out) {
        if (client == null || in == null || out == null) {
            throw new IllegalArgumentException("El controlador y las abstracciones de E/S son obligatorios.");
        }
        this.client = client;
        this.in = in;
        this.out = out;
    }

    /**
     * Inicia el ciclo de lectura de opciones hasta que el usuario decida salir.
     */
    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            Integer option = readInt("Seleccione una opción: ");
            if (option == null) {
                continue;
            }
            running = dispatchOption(option);
        }
        in.close();
        out.showLine("Sesión de monitoreo finalizada.");
    }

    private boolean dispatchOption(int option) {
        switch (option) {
            case OPTION_REGISTER_WITH_TYPE -> handleRegisterWithType();
            case OPTION_REGISTER_EXISTING_TYPE -> handleRegisterExistingType();
            case OPTION_REGISTER_BATCH -> handleRegisterBatch();
            case OPTION_UPDATE_POSITION -> handleUpdatePosition();
            case OPTION_LIST_STOPS -> client.showAllStops();
            case OPTION_LIST_TYPES -> client.showUniqueTypes();
            case OPTION_MEMORY_REPORT -> client.showMemoryReport();
            case OPTION_EXIT -> {
                return false;
            }
            default -> out.showError("Opción no válida. Intente nuevamente.");
        }
        return true;
    }

    private void printMenu() {
        out.showLine("");
        out.showLine("=== TABLERO DE FLOTA Y PARADAS (PATRÓN FLYWEIGHT) ===");
        out.showLine("1. Registrar parada o vehículo (con definición de tipo)");
        out.showLine("2. Registrar parada o vehículo reutilizando tipo existente");
        out.showLine("3. Registrar lote de unidades compartiendo un mismo tipo");
        out.showLine("4. Actualizar coordenadas de una unidad");
        out.showLine("5. Listar paradas y vehículos en el mapa");
        out.showLine("6. Listar tipos únicos (StopType) en caché");
        out.showLine("7. Ver reporte de optimización de memoria");
        out.showLine("0. Salir");
    }

    private void handleRegisterWithType() {
        String unitCode = readText("Código de unidad/parada (ej. BUS-101): ");
        Double x = readDouble("Coordenada X: ");
        Double y = readDouble("Coordenada Y: ");
        String typeKey = readText("Clave de tipo (ej. ARTICULADO): ");
        String category = readText("Categoría (ej. Bus Articulado): ");
        String iconName = readText("Nombre del ícono (ej. icon_bus_red): ");
        String lineColor = readText("Color de línea (ej. Rojo): ");
        Integer capacity = readInt("Capacidad estándar: ");
        if (x == null || y == null || capacity == null) {
            return;
        }
        client.registerStopWithType(unitCode, x, y, typeKey, category, iconName, lineColor, capacity);
    }

    private void handleRegisterExistingType() {
        String unitCode = readText("Código de unidad/parada: ");
        Double x = readDouble("Coordenada X: ");
        Double y = readDouble("Coordenada Y: ");
        String typeKey = readText("Clave de tipo ya registrado: ");
        if (x == null || y == null) {
            return;
        }
        client.registerStopWithExistingType(unitCode, x, y, typeKey);
    }

    private void handleRegisterBatch() {
        String typeKey = readText("Clave de tipo compartido: ");
        String category = readText("Categoría: ");
        String iconName = readText("Nombre del ícono: ");
        String lineColor = readText("Color de línea: ");
        Integer capacity = readInt("Capacidad estándar: ");
        String unitPrefix = readText("Prefijo de unidad (ej. PAR): ");
        Integer count = readInt("Cantidad de unidades a crear: ");
        Double startX = readDouble("Coordenada X inicial: ");
        Double startY = readDouble("Coordenada Y inicial: ");
        Double stepX = readDouble("Incremento en X por unidad: ");
        Double stepY = readDouble("Incremento en Y por unidad: ");
        if (capacity == null || count == null || startX == null || startY == null
                || stepX == null || stepY == null) {
            return;
        }
        client.registerBatchStops(
                typeKey,
                category,
                iconName,
                lineColor,
                capacity,
                unitPrefix,
                count,
                startX,
                startY,
                stepX,
                stepY);
    }

    private void handleUpdatePosition() {
        String unitCode = readText("Código de unidad a mover: ");
        Double newX = readDouble("Nueva coordenada X: ");
        Double newY = readDouble("Nueva coordenada Y: ");
        if (newX == null || newY == null) {
            return;
        }
        client.updateStopPosition(unitCode, newX, newY);
    }

    private String readText(String prompt) {
        out.show(prompt);
        return in.nextLine();
    }

    private Integer readInt(String prompt) {
        out.show(prompt);
        String raw = in.nextLine();
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            out.showError("Debe ingresar un número entero válido.");
            return null;
        }
    }

    private Double readDouble(String prompt) {
        out.show(prompt);
        String raw = in.nextLine();
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException ex) {
            out.showError("Debe ingresar un número decimal válido.");
            return null;
        }
    }
}
