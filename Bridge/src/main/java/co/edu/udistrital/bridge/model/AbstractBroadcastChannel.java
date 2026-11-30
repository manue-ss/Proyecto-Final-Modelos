package co.edu.udistrital.bridge.model;

/**
 * Base común para los canales de difusión concretos que centraliza la validación
 * de argumentos y el nombre del canal.
 */
public abstract class AbstractBroadcastChannel implements BroadcastChannel {

    private final String channelName;

    /**
     * Inicializa el canal con su nombre descriptivo.
     *
     * @param channelName nombre del canal de difusión
     */
    protected AbstractBroadcastChannel(String channelName) {
        if (channelName == null || channelName.isBlank()) {
            throw new IllegalArgumentException("El nombre del canal no puede estar vacío.");
        }
        this.channelName = channelName.trim();
    }

    @Override
    public String getChannelName() {
        return channelName;
    }

    @Override
    public String transmit(String alertType, String routeCode, String detailMessage) {
        validateText(alertType, "El tipo de alerta no puede estar vacío.");
        validateText(routeCode, "El código de ruta no puede estar vacío.");
        validateText(detailMessage, "El detalle de la alerta no puede estar vacío.");
        return formatTransmission(alertType.trim(), routeCode.trim(), detailMessage.trim());
    }

    /**
     * Formatea el mensaje según las características del canal concreto.
     *
     * @param alertType tipo de alerta ya validado
     * @param routeCode código de ruta ya validado
     * @param detailMessage detalle de la alerta ya validado
     * @return mensaje formateado para el canal
     */
    protected abstract String formatTransmission(String alertType, String routeCode, String detailMessage);

    private static void validateText(String value, String errorMessage) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
