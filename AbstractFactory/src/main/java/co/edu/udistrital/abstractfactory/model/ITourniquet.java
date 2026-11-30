package co.edu.udistrital.abstractfactory.model;

/**
 * Contrato para los torniquetes de acceso de una estación multimodal.
 */
public interface ITourniquet {

    /**
     * Valida la credencial y descuenta la tarifa correspondiente si posee saldo
     * suficiente.
     *
     * @param credential identificador de la credencial del pasajero
     *
     * @return {@code true} si el acceso fue concedido; {@code false} si fue
     *         rechazado
     *
     * @throws IllegalArgumentException si la credencial es nula, vacía o supera
     *                                  el formato permitido
     */
    boolean validateAccess(String credential);

    /**
     * Desbloquea el mecanismo físico del torniquete para permitir el paso.
     */
    void unlock();

    /**
     * Bloquea el mecanismo físico del torniquete.
     */
    void lock();

    /**
     * Registra un mensaje de estado en el torniquete.
     *
     * @param message descripción del estado actual
     */
    void showStatus(String message);

    /**
     * Indica si el torniquete se encuentra desbloqueado.
     *
     * @return {@code true} si está desbloqueado; {@code false} en caso
     *         contrario
     */
    boolean isUnlocked();

    /**
     * Retorna el último mensaje de estado registrado por el torniquete.
     *
     * @return último estado formateado
     */
    String getLastStatus();
}
