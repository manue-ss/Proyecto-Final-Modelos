package co.edu.udistrital.singleton.model;

/**
 * Estados posibles de la jornada operativa del centro de control.
 */
public enum ShiftState {
    /**
     * Jornada abierta: permite el avance del reloj y el registro de despachos.
     */
    OPEN,
    /**
     * Jornada cerrada: bloquea el avance del reloj y nuevos despachos.
     */
    CLOSED
}
