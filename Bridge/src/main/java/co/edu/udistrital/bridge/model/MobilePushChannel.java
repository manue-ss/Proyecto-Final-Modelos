package co.edu.udistrital.bridge.model;

/**
 * Canal concreto que representa una notificación push hacia la aplicación móvil del viajero.
 */
public class MobilePushChannel extends AbstractBroadcastChannel {

    private static final String CHANNEL_NAME = "Notificación Push Móvil";

    /**
     * Crea una instancia del canal de notificación push móvil.
     */
    public MobilePushChannel() {
        super(CHANNEL_NAME);
    }

    @Override
    protected String formatTransmission(String alertType, String routeCode, String detailMessage) {
        return "[PUSH] (" + alertType + ") Ruta " + routeCode + " - " + detailMessage;
    }
}
