package co.edu.udistrital.singleton.controller;

import co.edu.udistrital.singleton.model.IOperationalClock;
import co.edu.udistrital.singleton.view.IClockView;

import java.util.Objects;

/**
 * Controlador de caja negra que media entre la vista y el modelo Singleton
 * {@link IOperationalClock}. Orquesta los casos de uso del centro de control y
 * delega resultados o errores a {@link IClockView}.
 */
public class Client {

    private final IOperationalClock clock;
    private final IClockView view;

    /**
     * Construye el controlador inyectando las abstracciones del reloj operativo
     * y la vista.
     *
     * @param clock abstracción del reloj operativo único
     * @param view  abstracción de presentación de salida
     */
    public Client(IOperationalClock clock, IClockView view) {
        this.clock = Objects.requireNonNull(clock,
                "El reloj operativo no puede ser nulo.");
        this.view = Objects.requireNonNull(view,
                "La vista de reloj no puede ser nula.");
    }

    /**
     * Consulta el estado actual del reloj operativo y lo envía a la vista.
     *
     * @param consumerName nombre del subsistema consumidor que consulta
     */
    public void showClockStatus(String consumerName) {
        try {
            String validConsumer = validateConsumer(consumerName);
            view.showStatus(clock.getSnapshot(), validConsumer);
        }
        catch (RuntimeException e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Avanza la hora oficial del reloj en los minutos indicados.
     *
     * @param consumerName subsistema que solicita el avance
     * @param minutes      cantidad de minutos positivos a avanzar
     */
    public void advanceMinutes(String consumerName, int minutes) {
        try {
            clock.advanceMinutes(minutes, consumerName);
            view.showMinutesAdvanced(consumerName.trim(), minutes,
                    clock.getSnapshot());
        }
        catch (RuntimeException e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Abre la jornada operativa desde el subsistema indicado.
     *
     * @param consumerName subsistema que solicita la apertura
     */
    public void openShift(String consumerName) {
        try {
            clock.openShift(consumerName);
            view.showShiftOpened(consumerName.trim(), clock.getSnapshot());
        }
        catch (RuntimeException e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Cierra la jornada operativa desde el subsistema indicado.
     *
     * @param consumerName subsistema que solicita el cierre
     */
    public void closeShift(String consumerName) {
        try {
            clock.closeShift(consumerName);
            view.showShiftClosed(consumerName.trim(), clock.getSnapshot());
        }
        catch (RuntimeException e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Registra un evento de despacho con la marca de tiempo oficial vigente.
     *
     * @param consumerName subsistema que origina el evento
     * @param description  descripción del evento operativo
     */
    public void registerEvent(String consumerName, String description) {
        try {
            clock.recordEvent(consumerName, description);
            view.showEventRecorded(consumerName.trim(), description.trim(),
                    clock.getSnapshot());
        }
        catch (RuntimeException e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Solicita la visualización del historial completo de eventos del reloj.
     */
    public void showEventHistory() {
        try {
            view.showEventHistory(clock.getSnapshot());
        }
        catch (RuntimeException e) {
            view.showError(e.getMessage());
        }
    }

    private static String validateConsumer(String consumerName) {
        if (consumerName == null || consumerName.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del subsistema consumidor no puede estar vacío.");
        }
        return consumerName.trim();
    }
}
