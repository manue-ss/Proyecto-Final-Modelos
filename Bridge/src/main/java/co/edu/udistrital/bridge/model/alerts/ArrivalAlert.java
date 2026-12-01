package co.edu.udistrital.bridge.model.alerts;

import co.edu.udistrital.bridge.model.channels.IBroadcastChannel;

/**
 * Abstracción refinada para informar la próxima llegada de un vehículo a
 * estación.
 */
public class ArrivalAlert extends TravelerAlert {

    private final int etaMinutes;
    private final String platform;

    /**
     * Crea una alerta de próxima llegada para una ruta y canal específicos.
     *
     * @param channel    canal de difusión
     * @param routeCode  código de la ruta que arriba
     * @param message    mensaje informativo de llegada
     * @param etaMinutes tiempo estimado de llegada en minutos (cero o mayor)
     * @param platform   plataforma o andén de abordaje
     */
    public ArrivalAlert(
            IBroadcastChannel channel,
            String routeCode,
            String message,
            int etaMinutes,
            String platform
    ) {
        super(channel, routeCode, message);
        if (etaMinutes < 0) {
            throw new IllegalArgumentException(
                    "El tiempo estimado de llegada no puede ser negativo.");
        }
        this.etaMinutes = etaMinutes;
        this.platform = requireNonBlank(platform,
                "La plataforma o andén no puede estar vacía.");
    }

    /**
     * Retorna el tiempo estimado de llegada en minutos.
     *
     * @return minutos para la llegada
     */
    public int getEtaMinutes() {
        return etaMinutes;
    }

    /**
     * Retorna la plataforma o andén asignado.
     *
     * @return plataforma de abordaje
     */
    public String getPlatform() {
        return platform;
    }

    @Override
    protected String getAlertType() {
        return "Próxima Llegada";
    }

    @Override
    protected String buildDetailMessage() {
        return message + " (Llegada en " + etaMinutes + " min, plataforma "
                + platform + ")";
    }
}
