package co.edu.udistrital.decorator.view;

import co.edu.udistrital.decorator.model.FareConfig;
import co.edu.udistrital.decorator.model.TripBreakdown;

/**
 * Abstracción de salida de la vista para presentar tarifas, desgloses de viaje
 * y mensajes de estado o error sin acoplar el controlador a un medio concreto.
 */
public interface ITripOutput {

    /**
     * Muestra las tarifas y recargos vigentes del sistema.
     *
     * @param config configuración tarifaria vigente
     */
    void showFareConfig(FareConfig config);

    /**
     * Muestra el desglose detallado de un viaje urbano y sus decoradores activos.
     *
     * @param breakdown resumen inmutable del viaje calculado
     */
    void showTripBreakdown(TripBreakdown breakdown);

    /**
     * Muestra un mensaje informativo al usuario.
     *
     * @param message texto informativo
     */
    void showMessage(String message);

    /**
     * Muestra un mensaje de error controlado al usuario.
     *
     * @param errorMessage descripción del error
     */
    void showError(String errorMessage);
}
