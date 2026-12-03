package co.edu.udistrital.singleton.model;

import java.time.LocalTime;
import java.util.Objects;

/**
 * Registro inmutable de un evento operativo con marca de tiempo oficial.
 *
 * @param timestamp   hora oficial en que ocurrió el evento
 * @param subsystem   subsistema de transporte que originó el evento
 * @param description descripción breve del evento registrado
 */
public record DispatchEvent(LocalTime timestamp, String subsystem,
        String description) {

    /**
     * Valida los invariantes del evento antes de su creación.
     */
    public DispatchEvent {
        Objects.requireNonNull(timestamp,
                "La marca de tiempo del evento no puede ser nula.");
        if (subsystem == null || subsystem.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del subsistema no puede estar vacío.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "La descripción del evento no puede estar vacía.");
        }

        subsystem = subsystem.trim();
        description = description.trim();
    }
}
