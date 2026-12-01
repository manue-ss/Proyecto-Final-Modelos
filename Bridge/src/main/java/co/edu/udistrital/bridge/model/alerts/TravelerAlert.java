package co.edu.udistrital.bridge.model.alerts;

import co.edu.udistrital.bridge.model.channels.IBroadcastChannel;

/**
 * Abstracción del patrón Bridge que representa una alerta al viajero
 * desacoplada del canal físico o digital por el cual se difunde.
 */
public abstract class TravelerAlert {

    protected IBroadcastChannel channel;
    protected final String routeCode;
    protected final String message;

    /**
     * Construye una alerta al viajero asociada a un canal de difusión inicial.
     *
     * @param channel   canal de difusión encargado de transmitir la alerta
     * @param routeCode código de la ruta afectada
     * @param message   mensaje principal de la alerta
     */
    protected TravelerAlert(IBroadcastChannel channel, String routeCode,
            String message) {
        validateChannel(channel);
        this.channel = channel;
        this.routeCode = requireNonBlank(routeCode,
                "El código de ruta no puede estar vacío.");
        this.message = requireNonBlank(message,
                "El mensaje de la alerta no puede estar vacío.");
    }

    /**
     * Cambia dinámicamente el canal de difusión en tiempo de ejecución.
     *
     * @param channel nuevo canal de difusión
     */
    public void setChannel(IBroadcastChannel channel) {
        validateChannel(channel);
        this.channel = channel;
    }

    /**
     * Retorna el canal de difusión actualmente asociado a la alerta.
     *
     * @return canal de difusión actual
     */
    public IBroadcastChannel getChannel() {
        return channel;
    }

    /**
     * Retorna el código de la ruta asociada a la alerta.
     *
     * @return código de ruta
     */
    public String getRouteCode() {
        return routeCode;
    }

    /**
     * Retorna el mensaje base de la alerta.
     *
     * @return mensaje base
     */
    public String getMessage() {
        return message;
    }

    /**
     * Emite la alerta delegando la transmisión al canal configurado.
     *
     * @return resultado inmutable de la difusión
     */
    public AlertDispatchResult send() {
        String alertType = getAlertType();
        String detailMessage = buildDetailMessage();
        String formattedOutput = channel.transmit(alertType, routeCode,
                detailMessage);
        return new AlertDispatchResult(alertType, channel.getChannelName(),
                routeCode, formattedOutput);
    }

    /**
     * Retorna el nombre del tipo de alerta.
     *
     * @return tipo de alerta
     */
    protected abstract String getAlertType();

    /**
     * Construye el detalle específico de la alerta con sus datos de dominio.
     *
     * @return mensaje detallado de la alerta
     */
    protected abstract String buildDetailMessage();

    /**
     * Valida que una cadena no sea nula ni esté en blanco.
     *
     * @param value        texto a validar
     * @param errorMessage mensaje de error si es inválido
     *
     * @return texto recortado
     */
    protected static String requireNonBlank(String value, String errorMessage) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return value.trim();
    }

    private static void validateChannel(IBroadcastChannel channel) {
        if (channel == null) {
            throw new IllegalArgumentException(
                    "El canal de difusión no puede ser nulo.");
        }
    }
}
