package co.edu.udistrital.bridge.model.channels;

/**
 * Contrato Implementor del patrón Bridge para los canales físicos o digitales
 * de difusión de alertas en el sistema de transporte público.
 */
public interface IBroadcastChannel {

    /**
     * Retorna el nombre descriptivo del canal de difusión.
     *
     * @return nombre del canal
     */
    String getChannelName();

    /**
     * Transmite una alerta a través del canal concreto.
     *
     * @param alertType     tipo de alerta emitida
     * @param routeCode     código de la ruta de transporte
     * @param detailMessage contenido detallado de la alerta
     *
     * @return representación del mensaje emitido por el canal
     */
    String transmit(String alertType, String routeCode, String detailMessage);
}
