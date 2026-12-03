package co.edu.udistrital.observer;

/**
 * Interfaz observadora del patron Observer para recibir notificaciones cuando
 * cambia el estado operativo de una linea de transporte.
 */
public interface LineObserver {

    /**
     * Delimitador de campos utilizado en las representaciones crudas del modulo.
     */
    String FIELD_DELIMITER = "|";

    /**
     * Actualiza el observador ante un cambio de estado de la linea.
     *
     * @param lineCode identificador de la linea (no nulo ni vacio)
     * @param newStatus nuevo estado operativo (ej. NORMAL, DELAYED, SUSPENDED)
     */
    void onLineStatusChanged(String lineCode, String newStatus);

    /**
     * Obtiene el nombre o canal identificador del observador.
     *
     * @return nombre del canal observador
     */
    String getObserverName();

    /**
     * Obtiene la ultima notificacion cruda recibida por este observador.
     *
     * @return ultima notificacion cruda delimitada por {@link #FIELD_DELIMITER}
     */
    String getLastNotificationRaw();
}