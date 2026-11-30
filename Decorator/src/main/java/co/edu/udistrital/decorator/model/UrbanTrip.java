package co.edu.udistrital.decorator.model;

/**
 * Componente base del patrón Decorator que representa un viaje en el sistema
 * de transporte urbano y expone el cálculo acumulado de su tarifa y detalle.
 */
public interface UrbanTrip {

    /**
     * Calcula el costo total del viaje incluyendo los recargos aplicados.
     *
     * @return valor monetario total del pasaje
     */
    double getCost();

    /**
     * Obtiene la descripción acumulada del viaje base y sus adicionales.
     *
     * @return detalle descriptivo del trayecto
     */
    String getDescription();
}
