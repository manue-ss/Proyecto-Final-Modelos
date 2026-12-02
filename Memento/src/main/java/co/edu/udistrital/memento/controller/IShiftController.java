package co.edu.udistrital.memento.controller;

/**
 * Contrato del controlador que expone los casos de uso de programación de
 * turnos y puntos de control hacia la vista.
 */
public interface IShiftController {

    /**
     * Registra un nuevo turno de conductor con horas en formato {@code HH:mm}.
     */
    void addShift(
            String shiftId,
            String driverName,
            String routeCode,
            String busPlate,
            String startTimeText,
            String endTimeText);

    /**
     * Elimina un turno según su índice base cero en la programación.
     */
    void removeShift(int index);

    /**
     * Limpia todos los turnos de la programación actual.
     */
    void clearSchedule();

    /**
     * Solicita mostrar la programación actual de turnos.
     */
    void listCurrentSchedule();

    /**
     * Crea y almacena un punto de control etiquetado con el estado actual.
     */
    void saveCheckpoint(String label);

    /**
     * Solicita mostrar todos los puntos de control almacenados.
     */
    void listCheckpoints();

    /**
     * Restaura la programación al punto de control del índice indicado.
     */
    void restoreCheckpoint(int index);
}
