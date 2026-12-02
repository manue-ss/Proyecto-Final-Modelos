package co.edu.udistrital.memento.view;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.memento.controller.IShiftController;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.BooleanSupplier;

/**
 * Interfaz de usuario en consola para gestionar turnos de conductores y puntos
 * de control mediante un despacho dinámico de opciones.
 */
public class ConsoleShiftMenu {

    private final IShiftController controller;
    private final IIn in;
    private final IOut out;
    private final Map<Integer, MenuOption> options;

    /**
     * Construye el menú conectando el controlador y las abstracciones de I/O.
     */
    public ConsoleShiftMenu(IShiftController controller, IIn in, IOut out) {
        if (controller == null || in == null || out == null) {
            throw new IllegalArgumentException(
                    "El controlador y las abstracciones de I/O "
                    + "son obligatorios.");
        }
        this.controller = controller;
        this.in = in;
        this.out = out;
        this.options = createOptions();
    }

    /**
     * Inicia el ciclo interactivo del menú hasta que el usuario elija salir.
     */
    public void start() {
        out.showLine(
                "=== Sistema de Programación de Turnos (Patrón Memento) ===");
        boolean running = true;
        while (running) {
            showMenu();
            try {
                int choice = in.nextInt();
                MenuOption selected = options.get(choice);
                if (selected == null) {
                    out.showError("Opción no válida: " + choice);
                } else {
                    running = selected.action().getAsBoolean();
                }
            } catch (IllegalArgumentException e) {
                out.showError(e.getMessage());
            } catch (NoSuchElementException e) {
                out.showError("Entrada finalizada inesperadamente.");
                running = false;
            }
        }
    }

    private Map<Integer, MenuOption> createOptions() {
        Map<Integer, MenuOption> map = new LinkedHashMap<>();
        map.put(1, MenuOption.of(
                "Agregar turno de conductor", this::handleAddShift));

        map.put(2, MenuOption.of(
                "Eliminar turno por índice", this::handleRemoveShift));

        map.put(3, MenuOption.of(
                "Ver programación actual", controller::listCurrentSchedule));

        map.put(4, MenuOption.of(
                "Guardar punto de control (checkpoint)",
                this::handleSaveCheckpoint));

        map.put(5, MenuOption.of(
                "Listar puntos de control", controller::listCheckpoints));

        map.put(6, MenuOption.of(
                "Restaurar punto de control", this::handleRestoreCheckpoint));

        map.put(7, MenuOption.of(
                "Limpiar programación actual", controller::clearSchedule));

        map.put(0, new MenuOption("Salir", () -> {
            out.showLine("Cerrando el planificador de turnos.");
            return false;
        }));

        return Collections.unmodifiableMap(map);
    }

    private void showMenu() {
        out.showLine("");
        options.forEach((key, option)
                -> out.showLine(key + ". " + option.label()));
        out.show("Seleccione una opción: ");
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

        controller.addShift(
                shiftId, driverName, routeCode, busPlate, startTime, endTime);
    }

    private void handleRemoveShift() {
        out.show("Índice del turno a eliminar: ");

        controller.removeShift(in.nextInt());
    }

    private void handleSaveCheckpoint() {
        out.show("Etiqueta del punto de control: ");
        controller.saveCheckpoint(in.nextLine());
    }

    private void handleRestoreCheckpoint() {
        out.show("Índice del punto de control a restaurar: ");
        controller.restoreCheckpoint(in.nextInt());
    }

    private record MenuOption(String label, BooleanSupplier action) {

        private static MenuOption of(String label, Runnable action) {
            return new MenuOption(label, () -> {
                action.run();
                return true;
            });
        }

    }
}
