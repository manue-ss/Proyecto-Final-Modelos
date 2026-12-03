package co.edu.udistrital.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Sujeto concreto del patron Observer que monitorea el estado de una linea de
 * transporte ({@code NORMAL}, {@code DELAYED}, {@code SUSPENDED}) y notifica a
 * los observadores {@link LineObserver} suscritos en caliente.
 */
public class LineMonitor implements LineStatusSubject {

    private final String lineCode;
    private final List<LineObserver> observers = new ArrayList<>();
    private String currentStatus;

    /**
     * Crea un monitor para la linea indicada con estado inicial {@code NORMAL}.
     *
     * @param lineCode codigo de la linea monitoreada (no nulo ni vacio)
     * @throws IllegalArgumentException si {@code lineCode} es nulo o vacio
     */
    public LineMonitor(String lineCode) {
        if (lineCode == null || lineCode.isBlank()) {
            throw new IllegalArgumentException("El codigo de linea no puede ser nulo o vacio.");
        }
        this.lineCode = lineCode.trim().toUpperCase(Locale.ROOT);
        this.currentStatus = "NORMAL";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void subscribe(LineObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("El observador a suscribir no puede ser nulo.");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean unsubscribe(LineObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("El observador a desuscribir no puede ser nulo.");
        }
        return observers.remove(observer);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String changeStatus(String newStatus) {
        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("El nuevo estado de la linea no puede ser nulo o vacio.");
        }
        String normalizedStatus = newStatus.trim().toUpperCase(Locale.ROOT);
        this.currentStatus = normalizedStatus;

        List<LineObserver> snapshot = new ArrayList<>(observers);
        for (LineObserver observer : snapshot) {
            observer.onLineStatusChanged(this.lineCode, this.currentStatus);
        }

        return "Linea: " + this.lineCode
                + LineObserver.FIELD_DELIMITER + "Nuevo Estado: " + this.currentStatus
                + LineObserver.FIELD_DELIMITER + "Observadores Notificados: " + snapshot.size();
    }

    /**
     * Obtiene el codigo de la linea monitoreada.
     *
     * @return codigo de linea
     */
    public String getLineCode() {
        return lineCode;
    }

    /**
     * Obtiene el estado actual de la linea.
     *
     * @return estado actual
     */
    public String getCurrentStatus() {
        return currentStatus;
    }

    /**
     * Obtiene una vista inmodificable de los observadores suscritos.
     *
     * @return lista inmodificable de observadores
     */
    public List<LineObserver> getObservers() {
        return Collections.unmodifiableList(observers);
    }
}