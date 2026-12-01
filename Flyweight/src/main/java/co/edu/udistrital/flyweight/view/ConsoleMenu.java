package co.edu.udistrital.flyweight.view;

import co.edu.udistrital.flyweight.controller.Client;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.SequencedMap;
import java.util.function.BooleanSupplier;

/**
 * Interfaz de usuario por consola que captura las entradas del operador
 * mediante {@link IIn}/{@link IOut} y delega los casos de uso en
 * {@link Client}.
 */
public class ConsoleMenu {

    private final Client client;
    private final IIn in;
    private final IOut out;
    private final SequencedMap<Integer, MenuOption> options;

    /**
     * Construye el menú interactivo de consola.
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
                    "El controlador y las abstracciones de E/S son obligatorios.");
        }
        this.client = client;
        this.in = in;
        this.out = out;
        this.options = buildOptions();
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

    /**
     * Construye el mapa ordenado e inmutable de opciones disponibles del menú.
     */
    private SequencedMap<Integer, MenuOption> buildOptions() {

        SequencedMap<Integer, MenuOption> map = new LinkedHashMap<>();

        registerOption(map, 1, MenuOption.of(
                "Registrar parada o vehículo (con definición de tipo)",
                this::handleRegisterWithType));

        registerOption(map, 2, MenuOption.of(
                "Registrar parada o vehículo reutilizando tipo existente",
                this::handleRegisterExistingType));

        registerOption(map, 3, MenuOption.of(
                "Registrar lote de unidades comparztiendo un mismo tipo",
                this::handleRegisterBatch));

        registerOption(map, 4, MenuOption.of(
                "Actualizar coordenadas de una unidad",
                this::handleUpdatePosition));

        registerOption(map, 5, MenuOption.of(
                "Listar paradas y vehículos en el mapa",
                client::showAllStops));

        registerOption(map, 6, MenuOption.of(
                "Listar tipos únicos (StopType) en caché",
                client::showUniqueTypes));

        registerOption(map, 7, MenuOption.of(
                "Ver reporte de optimización de memoria",
                client::showMemoryReport));

        registerOption(map, 0, new MenuOption("Salir", () -> false));

        return Collections.unmodifiableSequencedMap(map);
    }

    /**
     * Registra una opción en el mapa validando que su clave numérica no esté
     * duplicada.
     */
    private void registerOption(
            SequencedMap<Integer, MenuOption> map,
            int key,
            MenuOption option) {
        if (map.putIfAbsent(key, option) != null) {
            throw new IllegalStateException("Opción de menú duplicada: " + key);
        }
    }

    /**
     * Ejecuta la acción asociada a la opción ingresada y retorna si el ciclo
     * continúa.
     */
    private boolean dispatchOption(int option) {
        MenuOption selected = options.get(option);
        if (selected == null) {
            out.showError("Opción no válida. Intente nuevamente.");
            return true;
        }
        return selected.action().getAsBoolean();
    }

    /**
     * Imprime el encabezado y las opciones registradas en orden secuencial.
     */
    private void printMenu() {
        out.showLine("");
        out.showLine("=== TABLERO DE FLOTA Y PARADAS (PATRÓN FLYWEIGHT) ===");
        options.forEach((key, option) -> out.showLine(key + ". " + option.label()));
    }

    /**
     * Captura los datos de una unidad y su tipo para registrarlos mediante el
     * controlador.
     */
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
        client.registerStopWithType(
                unitCode,
                x,
                y,
                typeKey,
                category,
                iconName,
                lineColor,
                capacity);
    }

    /**
     * Captura los datos de una unidad para asociarla a un tipo Flyweight
     * existente.
     */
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

    /**
     * Captura los parámetros de un lote de unidades que comparten un único
     * tipo.
     */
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

    /**
     * Captura las nuevas coordenadas extrínsecas de una unidad registrada.
     */
    private void handleUpdatePosition() {
        String unitCode = readText("Código de unidad a mover: ");
        Double newX = readDouble("Nueva coordenada X: ");
        Double newY = readDouble("Nueva coordenada Y: ");
        if (newX == null || newY == null) {
            return;
        }
        client.updateStopPosition(unitCode, newX, newY);
    }

    /**
     * Muestra un mensaje de solicitud y lee una línea de texto desde la
     * entrada.
     */
    private String readText(String prompt) {
        out.show(prompt);
        return in.nextLine();
    }

    /**
     * Solicita y convierte una entrada de texto en entero, o retorna
     * {@code null} si falla.
     */
    private Integer readInt(String prompt) {
        out.show(prompt);
        String raw = in.nextLine();
        if (raw == null) {
            out.showError("Entrada finalizada inesperadamente.");
            return null;
        }
        try {
            return Integer.valueOf(raw.trim());
        }
        catch (NumberFormatException ex) {
            out.showError("Debe ingresar un número entero válido.");
            return null;
        }
    }

    /**
     * Solicita y convierte una entrada de texto en decimal, o retorna
     * {@code null} si falla.
     */
    private Double readDouble(String prompt) {
        out.show(prompt);
        String raw = in.nextLine();
        if (raw == null) {
            out.showError("Entrada finalizada inesperadamente.");
            return null;
        }
        try {
            return Double.parseDouble(raw.trim());
        }
        catch (NumberFormatException ex) {
            out.showError("Debe ingresar un número decimal válido.");
            return null;
        }
    }

    /**
     * Entrada inmutable del menú que asocia una etiqueta visible con su acción
     * booleana.
     */
    private record MenuOption(String label, BooleanSupplier action) {

        /**
         * Adapta una acción sin valor de retorno para mantener activo el ciclo
         * del menú.
         */
        private static MenuOption of(String label, Runnable action) {
            return new MenuOption(label, () -> {
                action.run();
                return true;
            });
        }
    }
}
