package co.edu.udistrital.memento.model;

import java.util.List;

/**
 * Contrato del Originador en el patrón GoF Memento para la planificación de turnos de conductores.
 */
public interface IShiftPlanner {

    /**
     * Agrega un turno validando duplicados y conflictos horarios del mismo conductor.
     *
     * @param shift turno de conducción a registrar
     */
    void addShift(DriverShift shift);

    /**
     * Elimina el turno ubicado en la posición indicada.
     *
     * @param index índice base cero del turno en la programación actual
     */
    void removeShift(int index);

    /**
     * Elimina todos los turnos de la programación actual.
     */
    void clearShifts();

    /**
     * Retorna una vista inmutable de los turnos actualmente programados.
     *
     * @return lista inmutable de turnos actuales
     */
    List<DriverShift> getShifts();

    /**
     * Crea un memento opaco e inmutable con el estado actual de la programación.
     *
     * @param label etiqueta descriptiva del punto de control
     * @return instantánea inmutable del estado actual
     */
    ShiftSnapshot createSnapshot(String label);

    /**
     * Restaura la programación interna del planificador a partir de un memento previo.
     *
     * @param snapshot punto de control previamente generado por el planificador
     */
    void restore(ShiftSnapshot snapshot);
}
