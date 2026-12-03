package co.edu.udistrital.facade;

/**
 * Subsistema interno encargado de consolidar el conteo de servicios despachados
 * y el estado de cierre del turno en la terminal.
 */
public class ShiftSettlement {

    /**
     * Delimitador de campos utilizado en el resumen crudo del turno.
     */
    public static final String FIELD_DELIMITER = "|";

    private int dispatchedCount;
    private boolean shiftClosed;

    /**
     * Incrementa el conteo de servicios despachados en el turno activo.
     *
     * @throws IllegalStateException si el turno ya se encuentra cerrado
     */
    public void registerDispatchedService() {
        if (shiftClosed) {
            throw new IllegalStateException("No se pueden registrar servicios en un turno cerrado.");
        }
        dispatchedCount++;
    }

    /**
     * Cierra el turno actual consolidando los contadores del turno.
     *
     * @return resumen crudo del cierre de turno
     */
    public String consolidateShift() {
        shiftClosed = true;
        return "Turno: CERRADO"
                + FIELD_DELIMITER + "Servicios Despachados: " + dispatchedCount;
    }

    /**
     * Indica si el turno ya fue cerrado.
     *
     * @return {@code true} si el turno esta cerrado, {@code false} si esta abierto
     */
    public boolean isShiftClosed() {
        return shiftClosed;
    }

    /**
     * Obtiene la cantidad acumulada de servicios despachados en el turno.
     *
     * @return total de servicios despachados
     */
    public int getDispatchedCount() {
        return dispatchedCount;
    }
}