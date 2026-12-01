package co.edu.udistrital.bridge.model.channels;

/**
 * Canal concreto que representa una notificación push hacia la aplicación móvil
 * del viajero.
 */
public class MobilePush extends AbstractBroadcastChannel {

    @Override
    protected String formatTransmission(String alertType, String routeCode, String detailMessage) {
        return "[PUSH] (" + alertType + ") Ruta " + routeCode + " - " + detailMessage;
    }
}
