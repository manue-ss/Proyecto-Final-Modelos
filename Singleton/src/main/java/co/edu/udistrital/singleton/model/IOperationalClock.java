package co.edu.udistrital.singleton.model;

import java.time.LocalTime;
import java.util.List;

/**
 * Contrato del reloj operativo centralizado para los subsistemas de transporte
 * público.
 */
public interface IOperationalClock {

    /**
     * Configura los parámetros externos del reloj operativo e inicializa su
     * estado.
     *
     * @param config configuración tipada del reloj
     */
    void configure(ClockConfig config);

    /**
     * Inicia el hilo secundario que avanza el reloj automáticamente según el
     * intervalo configurado.
     */
    void startAutoAdvance();

    /**
     * Detiene de forma determinista el hilo secundario de avance automático.
     */
    void stopAutoAdvance();

    /**
     * Indica si el hilo secundario de avance automático está activo.
     *
     * @return {@code true} si el avance automático está en ejecución
     */
    boolean isAutoAdvanceRunning();

    /**
     * Obtiene la hora oficial de operación vigente.
     *
     * @return hora oficial actual
     */
    LocalTime getOfficialTime();

    /**
     * Indica si la jornada operativa se encuentra abierta.
     *
     * @return {@code true} si la jornada está abierta; {@code false} si está
     *         cerrada
     */
    boolean isShiftOpen();

    /**
     * Obtiene el estado tipado de la jornada operativa.
     *
     * @return estado actual de la jornada
     */
    ShiftState getShiftState();

    /**
     * Obtiene una copia inmutable del historial de eventos registrados.
     *
     * @return lista inmutable de eventos con marca de tiempo
     */
    List<DispatchEvent> getEvents();

    /**
     * Obtiene una instantánea consistente del reloj y su historial de eventos.
     *
     * @return instantánea actual del reloj operativo
     */
    ClockSnapshot getSnapshot();

    /**
     * Avanza la hora oficial en la cantidad de minutos indicada.
     *
     * @param minutes   minutos positivos a avanzar
     * @param subsystem subsistema que solicita el avance
     */
    void advanceMinutes(int minutes, String subsystem);

    /**
     * Abre la jornada operativa y registra el evento correspondiente.
     *
     * @param subsystem subsistema que solicita la apertura
     */
    void openShift(String subsystem);

    /**
     * Cierra la jornada operativa y registra el evento correspondiente.
     *
     * @param subsystem subsistema que solicita el cierre
     */
    void closeShift(String subsystem);

    /**
     * Registra un evento operativo asociado a un subsistema con la marca de
     * tiempo actual.
     *
     * @param subsystem   subsistema de transporte que genera el evento
     * @param description descripción del evento
     */
    void recordEvent(String subsystem, String description);
}
