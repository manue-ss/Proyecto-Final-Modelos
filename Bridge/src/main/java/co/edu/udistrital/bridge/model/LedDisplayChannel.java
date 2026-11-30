package co.edu.udistrital.bridge.model;

/**
 * Canal concreto que representa una pantalla LED instalada en estación.
 */
public class LedDisplayChannel extends AbstractBroadcastChannel {

    private static final String CHANNEL_NAME = "Pantalla LED de Estación";

    /**
     * Crea una instancia del canal de pantalla LED.
     */
    public LedDisplayChannel() {
        super(CHANNEL_NAME);
    }

    @Override
    protected String formatTransmission(String alertType, String routeCode, String detailMessage) {
        return "[LED] " + alertType.toUpperCase()
                + " | RUTA " + routeCode.toUpperCase()
                + " | " + detailMessage.toUpperCase();
    }
}
