package co.edu.udistrital.singleton.view;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.singleton.controller.Client;

import java.util.Objects;

/**
 * Menú interactivo de consola que captura las acciones del usuario y simula dos
 * paneles consumidores independientes operando sobre el mismo reloj oficial a
 * través de {@link Client}.
 */
public class ConsoleMenu {

    static final String CONSUMER_YARD = "Patio de Buses";
    static final String CONSUMER_BOARD = "Tablero de Salidas";

    private final IIn in;
    private final IOut out;
    private final Client client;
    private String activeConsumer;

    /**
     * Construye el menú interactivo de consola.
     *
     * @param in     abstracción de entrada de datos
     * @param out    abstracción de salida de texto
     * @param client controlador de casos de uso
     */
    public ConsoleMenu(IIn in, IOut out, Client client) {
        this.in = Objects.requireNonNull(in,
                "La entrada de consola no puede ser nula.");
        this.out = Objects.requireNonNull(out,
                "La salida de consola no puede ser nula.");
        this.client = Objects.requireNonNull(client,
                "El controlador Client no puede ser nulo.");

        this.activeConsumer = CONSUMER_YARD;
    }

    /**
     * Inicia el ciclo interactivo del menú hasta que el usuario decida salir.
     */
    public void start() {
        client.showClockStatus(activeConsumer);
        boolean running = true;
        while (running) {
            printMenu();
            int option = readIntOption();
            switch (option) {
                case 1 ->
                    toggleActiveConsumer();
                case 2 ->
                    handleAdvanceMinutes();
                case 3 ->
                    client.openShift(activeConsumer);
                case 4 ->
                    client.closeShift(activeConsumer);
                case 5 ->
                    handleRegisterEvent();
                case 6 ->
                    client.showClockStatus(activeConsumer);
                case 7 ->
                    client.showEventHistory();
                case 0 -> {
                    out.showLine("Cerrando consola del centro de control.");
                    running = false;
                }
                default ->
                    out.showError(
                            "Opción no válida. Seleccione un número entre 0 y 7.");
            }
        }
    }

    private void printMenu() {
        out.showLine("");
        out.showLine("Subsistema activo actual: " + activeConsumer);
        out.showLine("1. Cambiar subsistema activo (" + CONSUMER_YARD + " <-> "
                + CONSUMER_BOARD + ")");
        out.showLine("2. Avanzar minutos en el reloj oficial");
        out.showLine("3. Abrir jornada operativa");
        out.showLine("4. Cerrar jornada operativa");
        out.showLine("5. Registrar evento de despacho con marca de tiempo");
        out.showLine("6. Consultar hora oficial en ambos paneles");
        out.showLine("7. Ver historial de eventos");
        out.showLine("0. Salir");
        out.show("Seleccione una opción: ");
    }

    private void toggleActiveConsumer() {
        activeConsumer = activeConsumer.equals(CONSUMER_YARD) ? CONSUMER_BOARD
                : CONSUMER_YARD;
        out.showLine("Subsistema activo cambiado a: " + activeConsumer);
        client.showClockStatus(activeConsumer);
    }

    private void handleAdvanceMinutes() {
        out.show("Ingrese la cantidad de minutos a avanzar: ");
        try {
            int minutes = in.nextInt();
            client.advanceMinutes(activeConsumer, minutes);
        }
        catch (IllegalArgumentException e) {
            out.showError(e.getMessage());
        }
    }

    private void handleRegisterEvent() {
        out.show("Ingrese la descripción del evento (ej. Despacho Ruta K10): ");
        String description = in.nextLine();
        client.registerEvent(activeConsumer, description);
    }

    private int readIntOption() {
        try {
            return in.nextInt();
        }
        catch (IllegalArgumentException e) {
            return -1;
        }
    }
}
