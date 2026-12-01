package co.edu.udistrital.decorator.controller;

/**
 * Puerto de salida definido por el controlador para presentar tarifas,
 * desgloses de viaje y errores hacia la vista sin dependencias cíclicas.
 */
public interface ITripOutput {

    /**
     * Muestra las tarifas y recargos vigentes del sistema.
     *
     * @param rates resumen tarifario del controlador
     */
    void showFareRates(FareRates rates);

    /**
     * Muestra el desglose detallado de un viaje urbano y sus decoradores
     * activos.
     *
     * @param summary resumen del viaje calculado
     */
    void showTripSummary(TripSummary summary);

    /**
     * Muestra un mensaje de error controlado al usuario.
     *
     * @param errorMessage descripción del error
     */
    void showError(String errorMessage);
}
