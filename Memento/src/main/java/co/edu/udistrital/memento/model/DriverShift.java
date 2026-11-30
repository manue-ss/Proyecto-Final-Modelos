package co.edu.udistrital.memento.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Representa un turno inmutable asignado a un conductor dentro del sistema de transporte público.
 *
 * @param shiftId    identificador único del turno
 * @param driverName nombre completo del conductor asignado
 * @param routeCode  código de la ruta asignada
 * @param busPlate   placa o identificador del bus asignado
 * @param startTime  hora de inicio del turno
 * @param endTime    hora de finalización del turno
 */
public record DriverShift(
        String shiftId,
        String driverName,
        String routeCode,
        String busPlate,
        LocalTime startTime,
        LocalTime endTime) {

    /**
     * Valida los invariantes del turno de conducción.
     */
    public DriverShift {
        shiftId = requireNonBlank(shiftId, "El identificador del turno es obligatorio.");
        driverName = requireNonBlank(driverName, "El nombre del conductor es obligatorio.");
        routeCode = requireNonBlank(routeCode, "El código de la ruta es obligatorio.");
        busPlate = requireNonBlank(busPlate, "La placa del bus es obligatoria.");
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Las horas de inicio y fin del turno son obligatorias.");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora de finalización.");
        }
    }

    /**
     * Verifica si este turno se traslapa en horario con otro turno dado.
     *
     * @param other otro turno con el cual comparar
     * @return {@code true} si existe traslape horario; {@code false} en caso contrario
     */
    public boolean overlapsWith(DriverShift other) {
        if (other == null) {
            return false;
        }
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");

    /**
     * Crea un turno validando y parseando las horas en formato {@code HH:mm}.
     *
     * @param shiftId       identificador único del turno
     * @param driverName    nombre completo del conductor asignado
     * @param routeCode     código de la ruta asignada
     * @param busPlate      placa o identificador del bus asignado
     * @param startTimeText hora de inicio en formato {@code HH:mm}
     * @param endTimeText   hora de finalización en formato {@code HH:mm}
     * @return nueva instancia inmutable de {@link DriverShift}
     */
    public static DriverShift of(
            String shiftId,
            String driverName,
            String routeCode,
            String busPlate,
            String startTimeText,
            String endTimeText) {
        LocalTime start = parseTime(startTimeText, "inicio");
        LocalTime end = parseTime(endTimeText, "finalización");
        return new DriverShift(shiftId, driverName, routeCode, busPlate, start, end);
    }

    private static LocalTime parseTime(String text, String fieldLabel) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("La hora de " + fieldLabel + " es obligatoria.");
        }
        try {
            return LocalTime.parse(text.trim(), TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Formato inválido para hora de " + fieldLabel + ". Use HH:mm (ejemplo: 06:30).");
        }
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
