package co.edu.udistrital.memento.view;

import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.memento.model.DriverShift;
import co.edu.udistrital.memento.model.ShiftSnapshot;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Presentador de consola que formatea los resultados del planificador y delega
 * la escritura real en {@link IOut} de {@code CommonIO}.
 */
public class ConsoleShiftOutput implements IShiftOutput {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final IOut out;

    /**
     * Construye el presentador de consola sobre la abstracción de salida.
     */
    public ConsoleShiftOutput(IOut out) {
        if (out == null) {
            throw new IllegalArgumentException(
                    "La salida IOut es obligatoria.");
        }
        this.out = out;
    }

    @Override
    public void showShiftAdded(DriverShift shift) {
        out.showLine("Turno agregado: " + formatShift(shift));
    }

    @Override
    public void showShiftRemoved(int index) {
        out.showLine("Turno en la posición [" + index + "] eliminado.");
    }

    @Override
    public void showScheduleCleared() {
        out.showLine("La programación actual ha sido limpiada.");
    }

    @Override
    public void showSchedule(List<DriverShift> shifts) {
        out.showLine(
                "--- Programación actual de turnos ("
                        + shifts.size() + ") ---");
        if (shifts.isEmpty()) {
            out.showLine("  (Sin turnos programados)");
            return;
        }
        for (int i = 0; i < shifts.size(); i++) {
            out.showLine("  [" + i + "] " + formatShift(shifts.get(i)));
        }
    }

    @Override
    public void showCheckpointSaved(int index, ShiftSnapshot snapshot) {
        out.showLine(
                "Punto de control guardado [" + index + "]: '"
                        + snapshot.getLabel() + "' ("
                        + snapshot.getShiftCount() + " turnos, "
                        + snapshot.getCreatedAt().format(TIMESTAMP_FORMATTER)
                        + ").");
    }

    @Override
    public void showCheckpoints(List<ShiftSnapshot> snapshots) {
        out.showLine(
                "--- Puntos de control guardados ("
                        + snapshots.size() + ") ---");
        if (snapshots.isEmpty()) {
            out.showLine("  (No hay puntos de control registrados)");
            return;
        }
        for (int i = 0; i < snapshots.size(); i++) {
            ShiftSnapshot snapshot = snapshots.get(i);
            out.showLine(
                    "  [" + i + "] " + snapshot.getLabel()
                            + " | Turnos: " + snapshot.getShiftCount()
                            + " | Creado: "
                            + snapshot.getCreatedAt()
                                    .format(TIMESTAMP_FORMATTER));
        }
    }

    @Override
    public void showCheckpointRestored(
            int index,
            ShiftSnapshot snapshot,
            List<DriverShift> restoredShifts) {
        out.showLine(
                "Programación restaurada al punto de control [" + index
                        + "]: '" + snapshot.getLabel() + "'.");
        showSchedule(restoredShifts);
    }

    @Override
    public void showError(String message) {
        out.showError(message);
    }

    private String formatShift(DriverShift shift) {
        return shift.shiftId()
                + " | Conductor: " + shift.driverName()
                + " | Ruta: " + shift.routeCode()
                + " | Bus: " + shift.busPlate()
                + " | Horario: " + shift.startTime()
                + " - " + shift.endTime();
    }
}
