package co.edu.udistrital.singleton.model;

import java.time.LocalTime;
import java.util.Objects;

/**
 * Representa un subsistema consumidor del centro de control (por ejemplo, patio
 * de buses, tablero de salidas o registro de incidencias) que consulta y opera
 * sobre el reloj compartido.
 */
public class DispatchConsumer {

    private final String subsystemName;
    private final IOperationalClock clock;

    /**
     * Crea un consumidor asociado al reloj operativo único del sistema.
     *
     * @param subsystemName nombre identificador del subsistema
     */
    public DispatchConsumer(String subsystemName) {
        this(subsystemName, OperationalClock.getInstance());
    }

    /**
     * Crea un consumidor inyectando la abstracción del reloj operativo.
     *
     * @param subsystemName nombre identificador del subsistema
     * @param clock         referencia al reloj operativo
     */
    public DispatchConsumer(String subsystemName, IOperationalClock clock) {
        if (subsystemName == null || subsystemName.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del subsistema consumidor no puede estar vacío.");
        }

        this.subsystemName = subsystemName.trim();
        this.clock = Objects.requireNonNull(clock,
                "El reloj operativo no puede ser nulo.");
    }

    /**
     * Retorna el nombre del subsistema consumidor.
     *
     * @return nombre del subsistema
     */
    public String getSubsystemName() {
        return subsystemName;
    }

    /**
     * Consulta la hora oficial vigente en el reloj compartido.
     *
     * @return hora oficial actual
     */
    public LocalTime consultOfficialTime() {
        return clock.getOfficialTime();
    }

    /**
     * Consulta si la jornada operativa se encuentra abierta.
     *
     * @return {@code true} si está abierta
     */
    public boolean isShiftOpen() {
        return clock.isShiftOpen();
    }

    /**
     * Solicita avanzar la hora oficial en nombre de este subsistema.
     *
     * @param minutes minutos positivos a avanzar
     */
    public void advanceMinutes(int minutes) {
        clock.advanceMinutes(minutes, subsystemName);
    }

    /**
     * Solicita abrir la jornada operativa en nombre de este subsistema.
     */
    public void openShift() {
        clock.openShift(subsystemName);
    }

    /**
     * Solicita cerrar la jornada operativa en nombre de este subsistema.
     */
    public void closeShift() {
        clock.closeShift(subsystemName);
    }

    /**
     * Registra un evento operativo en nombre de este subsistema.
     *
     * @param description descripción del evento
     */
    public void logEvent(String description) {
        clock.recordEvent(subsystemName, description);
    }
}
