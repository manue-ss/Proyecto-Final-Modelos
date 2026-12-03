package co.edu.udistrital.observer;

/**
 * Interfaz sujeto del patron Observer para administrar suscripciones de
 * {@link LineObserver} y notificar cambios de estado de una linea.
 */
public interface LineStatusSubject {

    /**
     * Suscribe un observador para recibir actualizaciones de estado.
     *
     * @param observer observador a suscribir (no nulo)
     * @throws IllegalArgumentException si {@code observer} es nulo
     */
    void subscribe(LineObserver observer);

    /**
     * Desuscribe un observador para detener notificaciones posteriores.
     *
     * @param observer observador a desuscribir (no nulo)
     * @return {@code true} si estaba suscrito y fue removido
     * @throws IllegalArgumentException si {@code observer} es nulo
     */
    boolean unsubscribe(LineObserver observer);

    /**
     * Actualiza el estado de la linea y notifica a todos los observadores
     * activos.
     *
     * @param newStatus nuevo estado de la linea (no nulo ni vacio)
     * @return resumen crudo del cambio de estado delimitado por
     *         {@link LineObserver#FIELD_DELIMITER}
     * @throws IllegalArgumentException si {@code newStatus} es nulo o vacio
     */
    String changeStatus(String newStatus);
}