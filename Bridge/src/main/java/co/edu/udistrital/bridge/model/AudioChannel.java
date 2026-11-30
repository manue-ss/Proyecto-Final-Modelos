package co.edu.udistrital.bridge.model;

/**
 * Canal concreto que representa una terminal de audio o perifoneo en estación.
 */
public class AudioChannel extends AbstractBroadcastChannel {

    private static final String CHANNEL_NAME = "Terminal de Audio";

    /**
     * Crea una instancia del canal de audio.
     */
    public AudioChannel() {
        super(CHANNEL_NAME);
    }

    @Override
    protected String formatTransmission(String alertType, String routeCode, String detailMessage) {
        return "[AUDIO] Atención viajeros de la ruta " + routeCode
                + ". " + alertType + ": " + detailMessage;
    }
}
