package co.edu.udistrital.bridge.model.alerts;

/**
 * Resultado inmutable de la emisión de una alerta hacia un canal de difusión.
 *
 * @param alertType       tipo de alerta emitida
 * @param channelName     nombre del canal utilizado
 * @param routeCode       código de la ruta afectada
 * @param formattedOutput mensaje final formateado por el canal
 */
public record AlertDispatchResult(
        String alertType,
        String channelName,
        String routeCode,
        String formattedOutput
        ) {

}
