package co.edu.udistrital.bridge.model.channels;

/**
 * Canal concreto que representa una pantalla LED instalada en estación.
 */
public class LedDisplay extends AbstractBroadcastChannel {

    @Override
    protected String formatTransmission(String alertType, String routeCode,
            String detailMessage) {
        return "[LED] " + alertType.toUpperCase()
                + " | RUTA " + routeCode.toUpperCase()
                + " | " + detailMessage.toUpperCase();
    }
}
