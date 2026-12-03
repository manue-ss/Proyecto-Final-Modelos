package co.edu.udistrital.memento.model;

import java.util.List;

/**
 * Contrato del Originador en el patrón GoF Memento para la planificación de
 * turnos de conductores.
 */
public interface IShiftPlanner {

    /**
     * Agrega un turno validando duplicados y traslapes del mismo conductor.
     */
    void addShift(DriverShift shift);

    /**
     * Elimina el turno ubicado en la posición base cero indicada.
     */
    void removeShift(int index);

    /**
     * Elimina todos los turnos de la programación actual.
     */
    void clearShifts();

    /**
     * Retorna una copia inmutable de los turnos programados.
     */
    List<DriverShift> getShifts();

    /**
     * Produce un memento opaco e inmutable con el estado actual.
     *
     * @param label etiqueta descriptiva del punto de control
     *
     * @return instantánea inmutable del estado actual
     */
    ShiftSnapshot createSnapshot(String label);

    /**
     * Restaura la programación interna a partir de un memento previo.
     */
    void restore(ShiftSnapshot snapshot);
}
