package co.edu.udistrital.observer;

/**
 * Observador concreto que representa la App de Pasajeros notificada ante
 * cambios de estado de una linea.
 */
public class PassengerAppObserver implements LineObserver {

    private final String observerName;
    private String lastLineCode;
    private String lastStatus;
    private int notificationCount;

    /**
     * Crea el observador de la app de pasajeros.
     *
     * @param observerName nombre del canal de app (no nulo ni vacio)
     * @throws IllegalArgumentException si {@code observerName} es nulo o vacio
     */
    public PassengerAppObserver(String observerName) {
        if (observerName == null || observerName.isBlank()) {
            throw new IllegalArgumentException("El nombre de la app no puede ser nulo o vacio.");
        }
        this.observerName = observerName.trim();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onLineStatusChanged(String lineCode, String newStatus) {
        this.lastLineCode = lineCode.trim().toUpperCase();
        this.lastStatus = newStatus.trim().toUpperCase();
        this.notificationCount++;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getObserverName() {
        return observerName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getLastNotificationRaw() {
        if (lastLineCode == null) {
            return "Canal: " + observerName
                    + FIELD_DELIMITER + "Linea: N/A"
                    + FIELD_DELIMITER + "Estado App: SIN_NOTIFICACION"
                    + FIELD_DELIMITER + "Eventos: 0";
        }
        return "Canal: " + observerName
                + FIELD_DELIMITER + "Linea: " + lastLineCode
                + FIELD_DELIMITER + "Estado App: " + lastStatus
                + FIELD_DELIMITER + "Eventos: " + notificationCount;
    }

    /**
     * Obtiene el ultimo estado recibido por la app de pasajeros.
     *
     * @return ultimo estado o {@code null} si aun no fue notificado
     */
    public String getLastStatus() {
        return lastStatus;
    }

    /**
     * Obtiene la cantidad de notificaciones recibidas.
     *
     * @return total de notificaciones recibidas
     */
    public int getNotificationCount() {
        return notificationCount;
    }
}