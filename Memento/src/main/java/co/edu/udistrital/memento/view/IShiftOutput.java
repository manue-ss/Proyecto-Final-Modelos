package co.edu.udistrital.memento.view;

import co.edu.udistrital.memento.model.DriverShift;
import co.edu.udistrital.memento.model.ShiftSnapshot;
import java.util.List;

/**
 * Abstracción de salida de la vista para presentar resultados y errores de la programación de turnos.
 */
public interface IShiftOutput {

    /**
     * Informa que un turno fue agregado exitosamente a la programación actual.
     *
     * @param shift turno registrado
     */
    void showShiftAdded(DriverShift shift);

    /**
     * Informa que un turno fue eliminado de la programación actual.
     *
     * @param index índice eliminado
     */
    void showShiftRemoved(int index);

    /**
     * Informa que la programación actual fue limpiada.
     */
    void showScheduleCleared();

    /**
     * Muestra la lista de turnos actualmente programados.
     *
     * @param shifts lista inmutable de turnos actuales
     */
    void showSchedule(List<DriverShift> shifts);

    /**
     * Informa que se guardó un nuevo punto de control en el historial.
     *
     * @param index    índice asignado al punto de control
     * @param snapshot metadatos del punto de control guardado
     */
    void showCheckpointSaved(int index, ShiftSnapshot snapshot);

    /**
     * Muestra todos los puntos de control almacenados en el historial.
     *
     * @param snapshots lista de instantáneas almacenadas
     */
    void showCheckpoints(List<ShiftSnapshot> snapshots);

    /**
     * Informa que la programación fue restaurada a partir de un punto de control previo.
     *
     * @param index          índice del punto de control restaurado
     * @param snapshot       metadatos del punto de control restaurado
     * @param restoredShifts turnos vigentes tras la restauración
     */
    void showCheckpointRestored(int index, ShiftSnapshot snapshot, List<DriverShift> restoredShifts);

    /**
     * Muestra un mensaje de error controlado al usuario.
     *
     * @param message descripción del error
     */
    void showError(String message);
}
