package co.edu.udistrital.chainofres.view;

import co.edu.udistrital.chainofres.controller.Client;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;

/**
 * Interfaz de usuario por consola para reportar incidencias operativas y consultar su escalamiento.
 */
public class IncidentConsoleMenu {

    private static final int OPTION_REPORT = 1;
    private static final int OPTION_HISTORY = 2;
    private static final int OPTION_EXIT = 3;

    private final Client client;
    private final IIn in;
    private final IOut out;

    /**
     * Crea el menú de consola conectando el controlador y las abstracciones de E/S.
     *
     * @param client controlador de casos de uso
     * @param in     abstracción de entrada de datos
     * @param out    abstracción de salida de texto
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public IncidentConsoleMenu(Client client, IIn in, IOut out) {
        if (client == null || in == null || out == null) {
            throw new IllegalArgumentException("El menú requiere Client, IIn e IOut no nulos.");
        }
        this.client = client;
        this.in = in;
        this.out = out;
    }

    /**
     * Inicia el ciclo interactivo del menú hasta que el usuario elija salir.
     */
    public void start() {
        boolean running = true;
        while (running) {
            showMenu();
            int option = readIntSafely();
            switch (option) {
                case OPTION_REPORT -> handleReportIncident();
                case OPTION_HISTORY -> client.showIncidentHistory();
                case OPTION_EXIT -> {
                    out.showLine("Cerrando centro de gestión de incidencias.");
                    running = false;
                }
                case Integer.MIN_VALUE -> {
                    // El error de formato ya fue reportado por readIntSafely.
                }
                default -> out.showError("Opción no válida. Seleccione 1, 2 o 3.");
            }
        }
        in.close();
    }

    private void showMenu() {
        out.showLine("");
        out.showLine("=== Sistema de Transporte Público - Escalamiento de Incidencias ===");
        out.showLine("1. Reportar incidencia operativa");
        out.showLine("2. Consultar historial de incidencias");
        out.showLine("3. Salir");
        out.show("Seleccione una opción: ");
    }

    private void handleReportIncident() {
        out.show("Código de incidencia (ej. INC-01): ");
        String code = in.nextLine();
        out.show("Estación o ruta (ej. Portal Norte / Troncal Caracas): ");
        String location = in.nextLine();
        out.show("Descripción de la novedad: ");
        String description = in.nextLine();
        out.showLine("Niveles de severidad: 1 = Menor (Estación), 2 = Media (Corredor), 3 = Crítica (Troncal)");
        out.show("Nivel de severidad (1-3): ");
        int severityLevel = readIntSafely();
        if (severityLevel == Integer.MIN_VALUE) {
            return;
        }
        client.reportIncident(code, location, description, severityLevel);
    }

    private int readIntSafely() {
        try {
            return in.nextInt();
        } catch (IllegalArgumentException e) {
            out.showError(e.getMessage());
            return Integer.MIN_VALUE;
        }
    }
}
