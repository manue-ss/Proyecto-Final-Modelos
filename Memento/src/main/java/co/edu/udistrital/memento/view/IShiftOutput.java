package co.edu.udistrital.memento.view;

import co.edu.udistrital.memento.model.DriverShift;
import co.edu.udistrital.memento.model.ShiftSnapshot;
import java.util.List;

/**
 * Abstracción de salida de la vista para presentar resultados y errores del
 * planificador de turnos.
 */
public interface IShiftOutput {

    /** Muestra el turno recién agregado a la programación. */
    void showShiftAdded(DriverShift shift);

    /** Confirma la eliminación del turno en la posición indicada. */
    void showShiftRemoved(int index);

    /** Confirma que la programación actual fue limpiada. */
    void showScheduleCleared();

    /** Presenta la lista de turnos actualmente programados. */
    void showSchedule(List<DriverShift> shifts);

    /** Informa el guardado de un punto de control con su índice asignado. */
    void showCheckpointSaved(int index, ShiftSnapshot snapshot);

    /** Lista todos los puntos de control almacenados en el historial. */
    void showCheckpoints(List<ShiftSnapshot> snapshots);

    /** Presenta el punto de control restaurado y los turnos vigentes. */
    void showCheckpointRestored(
            int index,
            ShiftSnapshot snapshot,
            List<DriverShift> restoredShifts);

    /** Muestra un mensaje de error controlado al usuario. */
    void showError(String message);
}
