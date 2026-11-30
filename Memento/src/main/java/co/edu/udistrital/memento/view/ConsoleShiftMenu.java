package co.edu.udistrital.memento.view;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.memento.controller.Client;

/**
 * Interfaz de usuario en consola para gestionar turnos de conductores y puntos de control.
 */
public class ConsoleShiftMenu {

    private static final int OPTION_EXIT = 0;
    private static final int OPTION_ADD_SHIFT = 1;
    private static final int OPTION_REMOVE_SHIFT = 2;
    private static final int OPTION_SHOW_SCHEDULE = 3;
    private static final int OPTION_SAVE_CHECKPOINT = 4;
    private static final int OPTION_LIST_CHECKPOINTS = 5;
    private static final int OPTION_RESTORE_CHECKPOINT = 6;
    private static final int OPTION_CLEAR_SCHEDULE = 7;

    private final Client client;
    private final IIn in;
    private final IOut out;

    /**
     * Construye el menú de consola conectando el controlador y las abstracciones de I/O.
     *
     * @param client controlador de casos de uso
     * @param in     abstracción de entrada
     * @param out    abstracción de salida
     */
    public ConsoleShiftMenu(Client client, IIn in, IOut out) {
        if (client == null || in == null || out == null) {
            throw new IllegalArgumentException("El controlador y las abstracciones de I/O son obligatorios.");
        }
        this.client = client;
        this.in = in;
        this.out = out;
    }

    /**
     * Inicia el ciclo interactivo del menú hasta que el usuario seleccione salir.
     */
    public void start() {
        out.showLine("=== Sistema de Programación de Turnos (Patrón Memento) ===");
        int option = -1;
        while (option != OPTION_EXIT) {
            showMenu();
            try {
                option = in.nextInt();
                dispatchOption(option);
            } catch (IllegalArgumentException e) {
                out.showError(e.getMessage());
            }
        }
    }

    private void showMenu() {
        out.showLine("");
        out.showLine("1. Agregar turno de conductor");
        out.showLine("2. Eliminar turno por índice");
        out.showLine("3. Ver programación actual");
        out.showLine("4. Guardar punto de control (checkpoint)");
        out.showLine("5. Listar puntos de control");
        out.showLine("6. Restaurar punto de control");
        out.showLine("7. Limpiar programación actual");
        out.showLine("0. Salir");
        out.show("Seleccione una opción: ");
    }

    private void dispatchOption(int option) {
        switch (option) {
            case OPTION_ADD_SHIFT -> handleAddShift();
            case OPTION_REMOVE_SHIFT -> handleRemoveShift();
            case OPTION_SHOW_SCHEDULE -> client.listCurrentSchedule();
            case OPTION_SAVE_CHECKPOINT -> handleSaveCheckpoint();
            case OPTION_LIST_CHECKPOINTS -> client.listCheckpoints();
            case OPTION_RESTORE_CHECKPOINT -> handleRestoreCheckpoint();
            case OPTION_CLEAR_SCHEDULE -> client.clearSchedule();
            case OPTION_EXIT -> out.showLine("Cerrando el planificador de turnos.");
            default -> out.showError("Opción no válida: " + option);
        }
    }

    private void handleAddShift() {
        out.show("ID del turno (ej. T-01): ");
        String shiftId = in.nextLine();
        out.show("Nombre del conductor: ");
        String driverName = in.nextLine();
        out.show("Código de ruta (ej. R-102): ");
        String routeCode = in.nextLine();
        out.show("Placa del bus (ej. WST-412): ");
        String busPlate = in.nextLine();
        out.show("Hora de inicio (HH:mm): ");
        String startTime = in.nextLine();
        out.show("Hora de fin (HH:mm): ");
        String endTime = in.nextLine();
        client.addShift(shiftId, driverName, routeCode, busPlate, startTime, endTime);
    }

    private void handleRemoveShift() {
        out.show("Índice del turno a eliminar: ");
        int index = in.nextInt();
        client.removeShift(index);
    }

    private void handleSaveCheckpoint() {
        out.show("Etiqueta del punto de control: ");
        String label = in.nextLine();
        client.saveCheckpoint(label);
    }

    private void handleRestoreCheckpoint() {
        out.show("Índice del punto de control a restaurar: ");
        int index = in.nextInt();
        client.restoreCheckpoint(index);
    }
}
