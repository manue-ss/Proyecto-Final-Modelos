package co.edu.udistrital.bridge.view;

/**
 * Abstracción de salida de la vista para presentar resultados de difusión y
 * errores sin acoplar el controlador a un medio concreto.
 */
public interface IAlertOutput {

    /**
     * Presenta el resultado de una alerta difundida por un canal.
     *
     * @param alertType       tipo de alerta emitida
     * @param channelName     nombre del canal de difusión utilizado
     * @param routeCode       código de la ruta afectada
     * @param formattedOutput mensaje formateado por el canal
     */
    void displayDispatchResult(String alertType, String channelName, 
            String routeCode, String formattedOutput);

    /**
     * Presenta un mensaje de error controlado al usuario.
     *
     * @param errorMessage descripción del error ocurrido
     */
    void displayError(String errorMessage);
}
