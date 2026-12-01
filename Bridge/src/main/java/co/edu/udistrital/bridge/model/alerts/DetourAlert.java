package co.edu.udistrital.bridge.model.alerts;

import co.edu.udistrital.bridge.model.channels.IBroadcastChannel;

/**
 * Abstracción refinada para informar desvíos temporales de recorrido.
 */
public class DetourAlert extends TravelerAlert {

    private final String alternateCorridor;

    /**
     * Crea un aviso de desvío para una ruta y canal específicos.
     *
     * @param channel           canal de difusión
     * @param routeCode         código de la ruta afectada
     * @param message           descripción del desvío
     * @param alternateCorridor corredor vial alterno habilitado
     */
    public DetourAlert(IBroadcastChannel channel, String routeCode,
            String message, String alternateCorridor) {
        super(channel, routeCode, message);
        this.alternateCorridor = requireNonBlank(
                alternateCorridor,
                "El corredor alterno no puede estar vacío."
        );
    }

    /**
     * Retorna el corredor alterno por el cual transita la ruta.
     *
     * @return corredor alterno
     */
    public String getAlternateCorridor() {
        return alternateCorridor;
    }

    @Override
    protected String getAlertType() {
        return "Aviso de Desvío";
    }

    @Override
    protected String buildDetailMessage() {
        return message + " (Desvío por: " + alternateCorridor + ")";
    }
}
