package co.edu.udistrital.singleton.model;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

/**
 * Instantánea inmutable del estado actual del reloj operativo del centro de
 * control.
 *
 * @param officialTime hora oficial de operación
 * @param shiftState   estado actual de la jornada
 * @param events       lista inmutable de eventos registrados con marca de
 *                     tiempo
 */
public record ClockSnapshot(LocalTime officialTime, ShiftState shiftState,
        List<DispatchEvent> events) {

    /**
     * Garantiza la inmutabilidad de la instantánea.
     */
    public ClockSnapshot {
        Objects.requireNonNull(officialTime,
                "La hora oficial no puede ser nula.");

        Objects.requireNonNull(shiftState,
                "El estado de la jornada no puede ser nulo.");

        events = events == null ? List.of() : List.copyOf(events);
    }
}
