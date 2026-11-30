package co.edu.udistrital.flyweight.model;

/**
 * Contrato Flyweight que define el estado intrínseco compartido e inmutable
 * de un tipo de parada o vehículo en el mapa del sistema de transporte público.
 */
public interface IStopType {

    /**
     * Obtiene la clave única que identifica este tipo en el caché.
     *
     * @return clave del tipo de parada o vehículo
     */
    String getTypeKey();

    /**
     * Obtiene la categoría operativa (por ejemplo, estación troncal o bus articulado).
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
     * Combina este estado intrínseco con el estado extrínseco de una unidad específica
     * para producir los datos de renderizado en el tablero.
     *
     * @param unitCode código único de la unidad o parada
     * @param x coordenada horizontal en el mapa
     * @param y coordenada vertical en el mapa
     * @return estructura inmutable con los datos completos de renderizado
     */
    StopRenderData renderAt(String unitCode, double x, double y);
}
