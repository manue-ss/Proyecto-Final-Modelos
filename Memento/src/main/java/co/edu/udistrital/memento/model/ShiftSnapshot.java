package co.edu.udistrital.memento.model;

import java.time.LocalDateTime;

/**
 * Interfaz estrecha del Memento en el patrón GoF Memento.
 * Expone solo metadatos de consulta para el guardián y la vista, ocultando el
 * estado interno de los turnos del originador.
 */
public interface ShiftSnapshot {

    /**
     * Etiqueta descriptiva asignada al punto de control.
     */
    String getLabel();

    /**
     * Fecha y hora de creación del punto de control.
     */
    LocalDateTime getCreatedAt();

    /**
     * Cantidad de turnos capturados en el punto de control.
     */
    int getShiftCount();
}
