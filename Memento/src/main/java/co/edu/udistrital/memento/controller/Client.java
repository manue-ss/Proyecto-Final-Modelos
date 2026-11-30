package co.edu.udistrital.memento.controller;

import co.edu.udistrital.memento.model.DriverShift;
import co.edu.udistrital.memento.model.IShiftHistory;
import co.edu.udistrital.memento.model.IShiftPlanner;
import co.edu.udistrital.memento.model.ShiftSnapshot;
import co.edu.udistrital.memento.view.IShiftOutput;

/**
 * Controlador de caja negra que coordina los casos de uso de programación de turnos
 * y puntos de control entre la vista y el modelo.
 */
public class Client {

    private final IShiftPlanner planner;
    private final IShiftHistory history;
    private final IShiftOutput output;

    /**
     * Construye el controlador inyectando sus colaboradores mediante abstracciones.
     *
     * @param planner originador de la programación de turnos
     * @param history guardián de los puntos de control
     * @param output  abstracción de salida de la vista
     */
    public Client(IShiftPlanner planner, IShiftHistory history, IShiftOutput output) {
        if (planner == null || history == null || output == null) {
            throw new IllegalArgumentException("Las dependencias del controlador son obligatorias.");
        }
        this.planner = planner;
        this.history = history;
        this.output = output;
    }

    /**
     * Registra un nuevo turno de conductor en la programación actual.
     *
     * @param shiftId       identificador único del turno
     * @param driverName    nombre del conductor
     * @param routeCode     código de la ruta
     * @param busPlate      placa del bus
     * @param startTimeText hora de inicio en formato {@code HH:mm}
     * @param endTimeText   hora de finalización en formato {@code HH:mm}
     */
    public void addShift(
            String shiftId,
            String driverName,
            String routeCode,
            String busPlate,
            String startTimeText,
            String endTimeText) {
        try {
            DriverShift shift = DriverShift.of(shiftId, driverName, routeCode, busPlate, startTimeText, endTimeText);
            planner.addShift(shift);
            output.showShiftAdded(shift);
        } catch (IllegalArgumentException | IllegalStateException e) {
            output.showError(e.getMessage());
        }
    }

    /**
     * Elimina un turno de la programación actual según su índice.
     *
     * @param index índice base cero del turno a eliminar
     */
    public void removeShift(int index) {
        try {
            planner.removeShift(index);
            output.showShiftRemoved(index);
        } catch (IndexOutOfBoundsException e) {
            output.showError(e.getMessage());
        }
    }

    /**
     * Limpia todos los turnos de la programación actual.
     */
    public void clearSchedule() {
        planner.clearShifts();
        output.showScheduleCleared();
    }

    /**
     * Solicita la visualización de la programación actual de turnos.
     */
    public void listCurrentSchedule() {
        output.showSchedule(planner.getShifts());
    }

    /**
     * Crea un punto de control etiquetado con el estado actual y lo guarda en el historial.
     *
     * @param label etiqueta descriptiva del punto de control
     */
    public void saveCheckpoint(String label) {
        try {
            ShiftSnapshot snapshot = planner.createSnapshot(label);
            history.save(snapshot);
            output.showCheckpointSaved(history.size() - 1, snapshot);
        } catch (IllegalArgumentException e) {
            output.showError(e.getMessage());
        }
    }

    /**
     * Solicita la visualización de todos los puntos de control almacenados.
     */
    public void listCheckpoints() {
        output.showCheckpoints(history.getAll());
    }

    /**
     * Restaura la programación del planificador al punto de control indicado por su índice.
     *
     * @param index índice base cero del punto de control a restaurar
     */
    public void restoreCheckpoint(int index) {
        try {
            ShiftSnapshot snapshot = history.get(index);
            planner.restore(snapshot);
            output.showCheckpointRestored(index, snapshot, planner.getShifts());
        } catch (IndexOutOfBoundsException | IllegalArgumentException e) {
            output.showError(e.getMessage());
        }
    }
}
