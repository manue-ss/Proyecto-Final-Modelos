package co.edu.udistrital.memento.controller;

import co.edu.udistrital.memento.model.DriverShift;
import co.edu.udistrital.memento.model.IShiftHistory;
import co.edu.udistrital.memento.model.IShiftPlanner;
import co.edu.udistrital.memento.model.ShiftSnapshot;
import co.edu.udistrital.memento.view.IShiftOutput;

/**
 * Controlador de caja negra que coordina los casos de uso entre la vista y el
 * modelo del patrón Memento.
 */
public class Client implements IShiftController {

    private final IShiftPlanner planner;
    private final IShiftHistory history;
    private final IShiftOutput output;

    /**
     * Construye el controlador inyectando sus dependencias por abstracción.
     */
    public Client(
            IShiftPlanner planner,
            IShiftHistory history,
            IShiftOutput output) {
        if (planner == null || history == null || output == null) {
            throw new IllegalArgumentException(
                    "Las dependencias del controlador son obligatorias.");
        }
        this.planner = planner;
        this.history = history;
        this.output = output;
    }

    @Override
    public void addShift(
            String shiftId,
            String driverName,
            String routeCode,
            String busPlate,
            String startTimeText,
            String endTimeText) {
        try {
            DriverShift shift = DriverShift.of(
                    shiftId,
                    driverName,
                    routeCode,
                    busPlate,
                    startTimeText,
                    endTimeText);
            planner.addShift(shift);
            output.showShiftAdded(shift);
        }
        catch (IllegalArgumentException | IllegalStateException e) {
            output.showError(e.getMessage());
        }
    }

    @Override
    public void removeShift(int index) {
        try {
            planner.removeShift(index);
            output.showShiftRemoved(index);
        }
        catch (IndexOutOfBoundsException e) {
            output.showError(e.getMessage());
        }
    }

    @Override
    public void clearSchedule() {
        planner.clearShifts();
        output.showScheduleCleared();
    }

    @Override
    public void listCurrentSchedule() {
        output.showSchedule(planner.getShifts());
    }

    @Override
    public void saveCheckpoint(String label) {
        try {
            ShiftSnapshot snapshot = planner.createSnapshot(label);
            history.save(snapshot);
            output.showCheckpointSaved(history.size() - 1, snapshot);
        }
        catch (IllegalArgumentException e) {
            output.showError(e.getMessage());
        }
    }

    @Override
    public void listCheckpoints() {
        output.showCheckpoints(history.getAll());
    }

    @Override
    public void restoreCheckpoint(int index) {
        try {
            ShiftSnapshot snapshot = history.get(index);
            planner.restore(snapshot);
            output.showCheckpointRestored(
                    index, snapshot, planner.getShifts());
        }
        catch (IndexOutOfBoundsException | IllegalArgumentException e) {
            output.showError(e.getMessage());
        }
    }
}
