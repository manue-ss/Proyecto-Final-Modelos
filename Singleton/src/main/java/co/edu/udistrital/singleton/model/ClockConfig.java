package co.edu.udistrital.singleton.model;

import java.time.LocalTime;
import java.util.Objects;

/**
 * Parámetros de configuración del reloj operativo cargados desde fuente externa.
 *
 * @param initialTime hora inicial del reloj al arrancar el sistema
 * @param openTime hora oficial en la que se abre automáticamente la jornada
 * @param closeTime hora oficial en la que se cierra automáticamente la jornada
 * @param tickIntervalMillis intervalo en milisegundos entre avances automáticos
 * @param minutesPerTick cantidad de minutos operativos que avanza cada tick automático
 */
public record ClockConfig(
        LocalTime initialTime,
        LocalTime openTime,
        LocalTime closeTime,
        long tickIntervalMillis,
        int minutesPerTick
) {

    /**
     * Valida los invariantes de configuración del reloj operativo.
     */
    public ClockConfig {
        Objects.requireNonNull(initialTime, "La hora inicial no puede ser nula.");
        Objects.requireNonNull(openTime, "La hora de apertura no puede ser nula.");
        Objects.requireNonNull(closeTime, "La hora de cierre no puede ser nula.");
        if (openTime.equals(closeTime)) {
            throw new IllegalArgumentException("La hora de apertura y la hora de cierre no pueden ser iguales.");
        }
        if (tickIntervalMillis <= 0) {
            throw new IllegalArgumentException("El intervalo de avance automático debe ser mayor que cero.");
        }
        if (minutesPerTick <= 0) {
            throw new IllegalArgumentException("Los minutos por tick automático deben ser mayores que cero.");
        }
    }
}
