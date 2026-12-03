package co.edu.udistrital.observer;

/**
 * Observador concreto que representa el Tablero de Estacion actualizado
 * automaticamente ante cambios de estado de una linea.
 */
public class StationBoardObserver implements LineObserver {

    private final String observerName;
    private String lastLineCode;
    private String lastStatus;
    private int notificationCount;

    /**
     * Crea el observador de tablero de estacion con un nombre descriptivo.
     *
     * @param observerName nombre del tablero (no nulo ni vacio)
     * @throws IllegalArgumentException si {@code observerName} es nulo o vacio
     */
    public StationBoardObserver(String observerName) {
        if (observerName == null || observerName.isBlank()) {
            throw new IllegalArgumentException("El nombre del tablero no puede ser nulo o vacio.");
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
                    + FIELD_DELIMITER + "Estado: SIN_NOTIFICACION"
                    + FIELD_DELIMITER + "Eventos: 0";
        }
        return "Canal: " + observerName
                + FIELD_DELIMITER + "Linea: " + lastLineCode
                + FIELD_DELIMITER + "Estado: " + lastStatus
                + FIELD_DELIMITER + "Eventos: " + notificationCount;
    }

    /**
     * Obtiene el ultimo estado recibido por este tablero.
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