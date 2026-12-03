package co.edu.udistrital.bridge.model.channels;

/**
 * Base común para los canales de difusión concretos que centraliza la
 * validación de argumentos y el nombre del canal.
 */
public abstract class AbstractBroadcastChannel implements IBroadcastChannel {

    @Override
    public String getChannelName() {
        return getClass().getSimpleName();
    }

    @Override
    public String transmit(String alertType, String routeCode,
            String detailMessage) {
        requireNotEmpty(alertType,
                "El tipo de alerta no puede estar vacío.");

        requireNotEmpty(routeCode, "El código de ruta no puede estar vacío.");

        requireNotEmpty(detailMessage,
                "El detalle de la alerta no puede estar vacío.");

        return formatTransmission(alertType.trim(), routeCode.trim(),
                detailMessage.trim());
    }

    /**
     * Formatea el mensaje según las características del canal concreto.
     *
     * @param alertType     tipo de alerta ya validado
     * @param routeCode     código de ruta ya validado
     * @param detailMessage detalle de la alerta ya validado
     *
     * @return mensaje formateado para el canal
     */
    protected abstract String formatTransmission(String alertType,
            String routeCode, String detailMessage);

    private static void requireNotEmpty(String value, String errorMessage) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
