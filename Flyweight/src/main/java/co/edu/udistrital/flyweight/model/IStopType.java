package co.edu.udistrital.flyweight.model;

/**
 * Contrato Flyweight sellado que define el estado intrínseco compartido e
 * inmutable de un tipo de parada o vehículo en el sistema de transporte.
 */
public sealed interface IStopType permits StopType {

    /**
     * Obtiene la clave única que identifica este tipo en el caché.
     *
     * @return clave del tipo de parada o vehículo
     */
    String getTypeKey();

    /**
     * Obtiene la categoría operativa (por ejemplo, estación troncal o bus
     * articulado).
     *
     * @return categoría del elemento
     */
    String getCategory();

    /**
     * Obtiene el identificador del ícono compartido para renderizado.
     *
     * @return nombre del ícono
     */
    String getIconName();

    /**
     * Obtiene el color de línea asociado en el mapa.
     *
     * @return color de la línea
     */
    String getLineColor();

    /**
     * Obtiene la capacidad estándar de pasajeros.
     *
     * @return capacidad estándar positiva
     */
    int getStandardCapacity();

    /**
     * Evalúa si una cantidad de pasajeros supera la capacidad estándar del tipo.
     *
     * @param passengerCount número de pasajeros a validar
     * @return {@code true} si supera la capacidad estándar
     */
    boolean exceedsCapacity(int passengerCount);
}
