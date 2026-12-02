package co.edu.udistrital.memento.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Turno inmutable asignado a un conductor de transporte público.
 *
 * @param shiftId    identificador único del turno
 * @param driverName nombre completo del conductor
 * @param routeCode  código de la ruta asignada
 * @param busPlate   placa o identificador del bus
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

    private static final DateTimeFormatter TIME_FORMATTER
            = DateTimeFormatter.ofPattern("H:mm");

    public DriverShift {
        shiftId = requireText(
                shiftId, "El identificador del turno es obligatorio.");
        driverName = requireText(
                driverName, "El nombre del conductor es obligatorio.");
        routeCode = requireText(
                routeCode, "El código de la ruta es obligatorio.");
        busPlate = requireText(
                busPlate, "La placa del bus es obligatoria.");
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Las horas de inicio y fin son obligatorias.");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException(
                    "La hora de inicio debe ser anterior a la de fin.");
        }
    }

    /**
     * Crea un turno validando y parseando horas en formato {@code HH:mm}.
     *
     * @throws IllegalArgumentException si algún dato o formato es inválido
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
        return new DriverShift(
                shiftId, driverName, routeCode, busPlate, start, end);
    }

    /**
     * Verifica si este turno se traslapa en horario con otro turno.
     */
    public boolean overlapsWith(DriverShift other) {
        if (other == null) {
            return false;
        }
        return startTime.isBefore(other.endTime)
                && other.startTime.isBefore(endTime);
    }

    private static LocalTime parseTime(String text, String fieldLabel) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "La hora de " + fieldLabel + " es obligatoria.");
        }
        try {
            return LocalTime.parse(text.trim(), TIME_FORMATTER);
        }
        catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Formato inválido para hora de " + fieldLabel
                    + ". Use HH:mm (ejemplo: 06:30).");
        }
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
