package co.edu.udistrital.singleton.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Reloj operativo único (Singleton) del centro de control de transporte
 * público. Garantiza una única instancia global sincronizada para la hora
 * oficial, el estado de la jornada, el avance automático en hilo secundario y
 * el registro de eventos.
 */
public final class OperationalClock implements IOperationalClock {

    private static final String AUTO_SUBSYSTEM = "Reloj Automático";
    private static final long SHUTDOWN_TIMEOUT_SECONDS = 2L;

    private final Object schedulerLock = new Object();
    private final List<DispatchEvent> events;

    private ClockConfig config;
    private LocalTime officialTime;
    private ShiftState shiftState;
    private ScheduledExecutorService scheduler;

    private static OperationalClock instance;

    /**
     * Titular estático perezoso que garantiza inicialización segura entre
     * hilos.
     */
    private static final class Holder {

    }

    private OperationalClock() {
        this.officialTime = LocalTime.MIDNIGHT;
        this.shiftState = ShiftState.OPEN;
        this.events = new ArrayList<>();
    }

    /**
     * Retorna la única instancia global del reloj operativo.
     *
     * @return instancia única de {@code OperationalClock}
     */
    public static OperationalClock getInstance() {
        if (instance == null) {
            instance = new OperationalClock();
        }
        return instance;
    }

    @Override
    public void configure(ClockConfig config) {
        Objects.requireNonNull(config, "La configuración del reloj no puede ser nula.");
        stopAutoAdvance();
        synchronized (this) {
            this.config = config;
            this.officialTime = config.initialTime();
            this.shiftState = isWithinOpenWindow(config.initialTime(),
                    config.openTime(), config.closeTime())
                    ? ShiftState.OPEN
                    : ShiftState.CLOSED;
            this.events.clear();
        }
    }

    @Override
    public void startAutoAdvance() {
        ClockConfig activeConfig;
        synchronized (this) {
            if (config == null) {
                throw new IllegalStateException(
                        "Debe configurar el reloj antes de iniciar el avance automático.");
            }
            activeConfig = config;
        }
        synchronized (schedulerLock) {
            if (scheduler != null && !scheduler.isShutdown()) {
                return;
            }
            scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "operational-clock-ticker");
                thread.setDaemon(true);
                return thread;
            });
            scheduler.scheduleAtFixedRate(
                    this::advanceAutomaticTick,
                    activeConfig.tickIntervalMillis(),
                    activeConfig.tickIntervalMillis(),
                    TimeUnit.MILLISECONDS
            );
        }
    }

    @Override
    public void stopAutoAdvance() {
        ScheduledExecutorService activeScheduler;
        synchronized (schedulerLock) {
            activeScheduler = scheduler;
            scheduler = null;
        }
        if (activeScheduler == null) {
            return;
        }
        activeScheduler.shutdownNow();
        try {
            activeScheduler.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public boolean isAutoAdvanceRunning() {
        synchronized (schedulerLock) {
            return scheduler != null && !scheduler.isShutdown();
        }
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
        String validSubsystem = validateText(subsystem,
                "El nombre del subsistema no puede estar vacío.");
        if (shiftState == ShiftState.CLOSED) {
            throw new IllegalStateException(
                    "No se puede avanzar el reloj operativo porque la jornada está cerrada.");
        }
        if (minutes <= 0) {
            throw new IllegalArgumentException(
                    "Los minutos a avanzar deben ser mayores que cero.");
        }
        officialTime = officialTime.plusMinutes(minutes);
        events.add(new DispatchEvent(officialTime, validSubsystem,
                "Avance de reloj operativo en " + minutes + " min"));
        evaluateAutomaticShiftTransition();
    }

    @Override
    public synchronized void openShift(String subsystem) {
        String validSubsystem = validateText(subsystem,
                "El nombre del subsistema no puede estar vacío.");
        if (shiftState == ShiftState.OPEN) {
            throw new IllegalStateException(
                    "La jornada operativa ya se encuentra abierta.");
        }

        shiftState = ShiftState.OPEN;
        events.add(new DispatchEvent(officialTime, validSubsystem,
                "Apertura de jornada operativa"));
    }

    @Override
    public synchronized void closeShift(String subsystem) {
        String validSubsystem = validateText(subsystem,
                "El nombre del subsistema no puede estar vacío.");
        if (shiftState == ShiftState.CLOSED) {
            throw new IllegalStateException(
                    "La jornada operativa ya se encuentra cerrada.");
        }

        shiftState = ShiftState.CLOSED;
        events.add(new DispatchEvent(officialTime, validSubsystem,
                "Cierre de jornada operativa"));
    }

    @Override
    public synchronized void recordEvent(String subsystem, String description) {
        String validSubsystem = validateText(subsystem,
                "El nombre del subsistema no puede estar vacío.");
        String validDescription = validateText(description,
                "La descripción del evento no puede estar vacía.");

        if (shiftState == ShiftState.CLOSED) {
            throw new IllegalStateException(
                    "No se pueden registrar eventos operativos con la jornada cerrada.");
        }

        events.add(new DispatchEvent(officialTime, validSubsystem,
                validDescription));
    }

    /**
     * Ejecuta un tick automático del reloj y evalúa apertura o cierre
     * automático de jornada.
     */
    synchronized void advanceAutomaticTick() {
        if (config == null) {
            return;
        }
        officialTime = officialTime.plusMinutes(config.minutesPerTick());
        evaluateAutomaticShiftTransition();
    }

    private void evaluateAutomaticShiftTransition() {
        if (config == null) {
            return;
        }
        if (officialTime.equals(config.openTime())
                && shiftState == ShiftState.CLOSED) {
            shiftState = ShiftState.OPEN;
            events.add(new DispatchEvent(officialTime, AUTO_SUBSYSTEM,
                    "Apertura automática de jornada operativa"));
        } else if (officialTime.isAfter(config.closeTime())
                && shiftState == ShiftState.OPEN) {
            shiftState = ShiftState.CLOSED;
            events.add(new DispatchEvent(officialTime, AUTO_SUBSYSTEM,
                    "Cierre automático de jornada operativa"));
        }
    }

    private static boolean isWithinOpenWindow(LocalTime time, LocalTime openTime,
            LocalTime closeTime) {
        if (openTime.isBefore(closeTime)) {
            return !time.isBefore(openTime) && time.isBefore(closeTime);
        }
        return !time.isBefore(openTime) || time.isBefore(closeTime);
    }

    private static String validateText(String value, String errorMessage) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return value.trim();
    }
}
