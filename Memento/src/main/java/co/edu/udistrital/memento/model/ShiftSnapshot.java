package co.edu.udistrital.memento.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Memento opaco e inmutable que encapsula un punto de control etiquetado de la programación de turnos.
 * <p>
 * Expone únicamente metadatos de consulta para el guardián y la vista, mientras restringe el acceso
 * al estado interno de los turnos al paquete del modelo.
 * </p>
 */
public final class ShiftSnapshot {

    private final String label;
    private final LocalDateTime createdAt;
    private final List<DriverShift> shifts;

    ShiftSnapshot(String label, LocalDateTime createdAt, List<DriverShift> shifts) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("La etiqueta del punto de control es obligatoria.");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("La fecha de creación del punto de control es obligatoria.");
        }
        if (shifts == null) {
            throw new IllegalArgumentException("La lista de turnos del punto de control no puede ser nula.");
        }
        this.label = label.trim();
        this.createdAt = createdAt;
        this.shifts = List.copyOf(shifts);
    }

    /**
     * Obtiene la etiqueta descriptiva asignada al punto de control.
     *
     * @return etiqueta del punto de control
     */
    public String getLabel() {
        return label;
    }

    /**
     * Obtiene la fecha y hora en que se registró el punto de control.
     *
     * @return marca temporal de creación
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Obtiene la cantidad de turnos capturados en este punto de control.
     *
     * @return número de turnos almacenados
     */
    public int getShiftCount() {
        return shifts.size();
    }

    List<DriverShift> getShifts() {
        return shifts;
    }
}
