package co.edu.udistrital.bridge.model.channels;

/**
 * Canal concreto que representa una terminal de audio o perifoneo en estación.
 */
public class Audio extends AbstractBroadcastChannel {

    @Override
    protected String formatTransmission(String alertType, String routeCode,
            String detailMessage) {
        return "[AUDIO] Atención viajeros de la ruta " + routeCode
                + ". " + alertType + ": " + detailMessage;
    }
}
