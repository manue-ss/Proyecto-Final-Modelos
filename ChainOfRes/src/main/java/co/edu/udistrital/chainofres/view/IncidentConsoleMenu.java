package co.edu.udistrital.chainofres.view;

import co.edu.udistrital.chainofres.controller.Client;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.SequencedMap;
import java.util.stream.Collectors;

/**
 * Interfaz de consola para reportar incidencias y consultar su escalamiento.
 */
public class IncidentConsoleMenu {

    private final Client client;
    private final IIn in;
    private final IOut out;
    private final SequencedMap<Integer, MenuOption> menuOptions;
    private boolean running;

    /**
     * Crea el menú de consola conectando controlador y abstracciones E/S.
     *
     * @param client controlador de casos de uso
     * @param in     abstracción de entrada de datos
     * @param out    abstracción de salida de texto
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public IncidentConsoleMenu(Client client, IIn in, IOut out) {
        if (client == null || in == null || out == null) {
            throw new IllegalArgumentException(
                    "El menú requiere Client, IIn e IOut no nulos.");
        }
        this.client = client;
        this.in = in;
        this.out = out;
        this.menuOptions = buildMenuOptions();
    }

    /**
     * Inicia el ciclo interactivo del menú hasta que el usuario elija salir.
     */
    public void start() {
        running = true;
        try {
            while (running) {
                showMenu();
                try {
                    int option = in.nextInt();
                    dispatchOption(option);
                } catch (IllegalArgumentException e) {
                    out.showError(e.getMessage());
                }
            }
        } finally {
            in.close();
        }
    }

    /**
     * Construye el mapa ordenado e inmutable de opciones disponibles del menú.
     *
     * @return mapa secuenciado con clave numérica y acción asociada
     */
    private SequencedMap<Integer, MenuOption> buildMenuOptions() {
        SequencedMap<Integer, MenuOption> options = new LinkedHashMap<>();
        options.put(1, new MenuOption(
                "Reportar incidencia operativa",
                this::handleReportIncident));
        options.put(2, new MenuOption(
                "Consultar historial de incidencias",
                client::showIncidentHistory));
        options.put(3, new MenuOption(
                "Salir",
                this::handleExit));
        return Collections.unmodifiableSequencedMap(options);
    }

    /**
     * Despacha la opción seleccionada o reporta error si no existe.
     *
     * @param option número de opción ingresado por el usuario
     */
    private void dispatchOption(int option) {
        MenuOption selected = menuOptions.get(option);
        if (selected == null) {
            showInvalidOptionError();
            return;
        }
        try {
            selected.action().run();
        } catch (RuntimeException e) {
            out.showError(e.getMessage());
        }
    }

    /**
     * Muestra en consola el encabezado y las opciones registradas en el mapa.
     */
    private void showMenu() {
        out.showLine("");
        out.showLine("=== Sistema de Transporte - Incidencias ===");
        menuOptions.forEach((key, option)
                -> out.showLine(key + ". " + option.label()));
        out.show("Seleccione una opción: ");
    }

    /**
     * Captura los datos de una nueva incidencia y los envía al controlador.
     */
    private void handleReportIncident() {
        out.show("Código de incidencia (ej. INC-01): ");
        String code = in.nextLine();
        out.show("Estación o ruta (ej. Portal Norte / Troncal Caracas): ");
        String location = in.nextLine();
        out.show("Descripción de la novedad: ");
        String description = in.nextLine();
        out.showLine("Niveles: 1 = Menor (Estación), "
                + "2 = Media (Corredor), 3 = Crítica (Troncal)");
        out.show("Nivel de severidad (1-3): ");
        try {
            int severity = in.nextInt();
            client.reportIncident(code, location, description, severity);
        } catch (IllegalArgumentException e) {
            out.showError(e.getMessage());
        }
    }

    /**
     * Finaliza el ciclo de ejecución del menú y muestra el mensaje de cierre.
     */
    private void handleExit() {
        out.showLine("Cerrando centro de gestión de incidencias.");
        running = false;
    }

    /**
     * Informa al usuario las opciones válidas disponibles en el menú.
     */
    private void showInvalidOptionError() {
        String validKeys = menuOptions.keySet().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
        out.showError("Opción no válida. Opciones disponibles: " + validKeys);
    }

    /**
     * Entrada del menú con su etiqueta visible y acción asociada.
     *
     * @param label  texto mostrado al usuario en el menú
     * @param action referencia al método que ejecuta la opción
     */
    private record MenuOption(String label, Runnable action) {
    }
}
