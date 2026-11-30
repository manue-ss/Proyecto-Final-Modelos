package co.edu.udistrital.bridge.model;

/**
 * Abstracción refinada para informar demoras operativas en una ruta.
 */
public class DelayAlert extends TravelerAlert {

    private static final String ALERT_TYPE = "Alerta de Demora";
    private final int delayMinutes;

    /**
     * Crea una alerta de demora para una ruta y canal específicos.
     *
     * @param channel canal de difusión
     * @param routeCode código de la ruta afectada
     * @param message motivo o descripción de la demora
     * @param delayMinutes minutos estimados de retraso (debe ser mayor a cero)
     */
    public DelayAlert(BroadcastChannel channel, String routeCode, String message, int delayMinutes) {
        super(channel, routeCode, message);
        if (delayMinutes <= 0) {
            throw new IllegalArgumentException("Los minutos de demora deben ser mayores a cero.");
        }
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
        return ALERT_TYPE;
    }

    @Override
    protected String buildDetailMessage() {
        return message + " (Demora estimada: " + delayMinutes + " min)";
    }
}
