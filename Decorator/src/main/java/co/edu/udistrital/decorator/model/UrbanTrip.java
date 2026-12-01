package co.edu.udistrital.decorator.model;

/**
 * Rol {@code Component} del patrón GoF Decorator: define el contrato común
 * para el viaje base y sus decoradores de recargo en el transporte urbano.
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
