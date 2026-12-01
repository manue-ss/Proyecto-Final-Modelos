package co.edu.udistrital.bridge.model.alerts;

import co.edu.udistrital.bridge.model.channels.IBroadcastChannel;

/**
 * Abstracción refinada para informar demoras operativas en una ruta.
 */
public class DelayAlert extends TravelerAlert {

    private final int delayMinutes;

    /**
     * Crea una alerta de demora para una ruta y canal específicos.
     *
     * @param channel      canal de difusión
     * @param routeCode    código de la ruta afectada
     * @param message      motivo o descripción de la demora
     * @param delayMinutes minutos estimados de retraso (debe ser mayor a cero)
     */
    public DelayAlert(IBroadcastChannel channel, String routeCode,
            String message, int delayMinutes) {
        if (delayMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Los minutos de demora deben ser mayores a cero.");
        }
        
        super(channel, routeCode, message);
        this.delayMinutes = delayMinutes;
    }

    /**
     * Retorna los minutos estimados de demora.
     *
     * @return minutos de demora
     */
    public int getDelayMinutes() {
        return delayMinutes;
    }

    @Override
    protected String getAlertType() {
        return "Alerta de Demora";
    }

    @Override
    protected String buildDetailMessage() {
        return message + " (Demora estimada: " + delayMinutes + " min)";
    }
}
