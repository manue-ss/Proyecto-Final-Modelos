package co.edu.udistrital.singleton.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Reloj operativo único (Singleton) del centro de control de transporte público.
 * Garantiza una única instancia global sincronizada para la hora oficial,
 * el estado de la jornada y el registro de eventos con marca de tiempo.
 */
public final class OperationalClock implements IOperationalClock {

    private static final LocalTime DEFAULT_START_TIME = LocalTime.of(5, 0);

    private LocalTime officialTime;
    private ShiftState shiftState;
    private final List<DispatchEvent> events;

    /**
     * Titular estático perezoso que garantiza inicialización segura entre hilos.
     */
    private static final class Holder {
        private static final OperationalClock INSTANCE = new OperationalClock();
    }

    private OperationalClock() {
        this.officialTime = DEFAULT_START_TIME;
        this.shiftState = ShiftState.OPEN;
        this.events = new ArrayList<>();
    }

    /**
     * Retorna la única instancia global del reloj operativo.
     *
     * @return instancia única de {@code OperationalClock}
     */
    public static OperationalClock getInstance() {
        return Holder.INSTANCE;
    }

    @Override
    public synchronized LocalTime getOfficialTime() {
        return officialTime;
    }

    @Override
    public synchronized boolean isShiftOpen() {
        return shiftState == ShiftState.OPEN;
    }

    @Override
    public synchronized ShiftState getShiftState() {
        return shiftState;
    }

    @Override
    public synchronized List<DispatchEvent> getEvents() {
        return List.copyOf(events);
    }

    @Override
    public synchronized ClockSnapshot getSnapshot() {
        return new ClockSnapshot(officialTime, shiftState, events);
    }

    @Override
    public synchronized void advanceMinutes(int minutes, String subsystem) {
        String validSubsystem = validateText(subsystem, "El nombre del subsistema no puede estar vacío.");
        if (shiftState == ShiftState.CLOSED) {
            throw new IllegalStateException("No se puede avanzar el reloj operativo porque la jornada está cerrada.");
        }
        if (minutes <= 0) {
            throw new IllegalArgumentException("Los minutos a avanzar deben ser mayores que cero.");
        }
        officialTime = officialTime.plusMinutes(minutes);
        events.add(new DispatchEvent(officialTime, validSubsystem, "Avance de reloj operativo en " + minutes + " min"));
    }

    @Override
    public synchronized void openShift(String subsystem) {
        String validSubsystem = validateText(subsystem, "El nombre del subsistema no puede estar vacío.");
        if (shiftState == ShiftState.OPEN) {
            throw new IllegalStateException("La jornada operativa ya se encuentra abierta.");
        }
        shiftState = ShiftState.OPEN;
        events.add(new DispatchEvent(officialTime, validSubsystem, "Apertura de jornada operativa"));
    }

    @Override
    public synchronized void closeShift(String subsystem) {
        String validSubsystem = validateText(subsystem, "El nombre del subsistema no puede estar vacío.");
        if (shiftState == ShiftState.CLOSED) {
            throw new IllegalStateException("La jornada operativa ya se encuentra cerrada.");
        }
        shiftState = ShiftState.CLOSED;
        events.add(new DispatchEvent(officialTime, validSubsystem, "Cierre de jornada operativa"));
    }

    @Override
    public synchronized void recordEvent(String subsystem, String description) {
        String validSubsystem = validateText(subsystem, "El nombre del subsistema no puede estar vacío.");
        String validDescription = validateText(description, "La descripción del evento no puede estar vacía.");
        if (shiftState == ShiftState.CLOSED) {
            throw new IllegalStateException("No se pueden registrar eventos operativos con la jornada cerrada.");
        }
        events.add(new DispatchEvent(officialTime, validSubsystem, validDescription));
    }

    /**
     * Restablece el estado inicial del reloj exclusivamente para aislamiento entre pruebas unitarias.
     */
    synchronized void resetForTest() {
        this.officialTime = DEFAULT_START_TIME;
        this.shiftState = ShiftState.OPEN;
        this.events.clear();
    }

    private static String validateText(String value, String errorMessage) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return value.trim();
    }
}
