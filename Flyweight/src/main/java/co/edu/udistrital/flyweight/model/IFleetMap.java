package co.edu.udistrital.flyweight.model;

import java.util.List;

/**
 * Contrato del tablero de monitoreo en tiempo real que gestiona las paradas y
 * vehículos de la flota aplicando el patrón Flyweight.
 */
public interface IFleetMap {

    /**
     * Registra una nueva parada o vehículo reutilizando o creando su tipo
     * compartido.
     *
     * @param unitCode         código único de la unidad o parada
     * @param x                coordenada horizontal
     * @param y                coordenada vertical
     * @param typeKey          clave del tipo Flyweight
     * @param category         categoría operativa
     * @param iconName         ícono asociado
     * @param lineColor        color de la línea
     * @param standardCapacity capacidad estándar
     * @return parada creada de solo lectura en el mapa
     */
    IMapStop addStop(
            String unitCode,
            double x,
            double y,
            String typeKey,
            String category,
            String iconName,
            String lineColor,
            int standardCapacity);

    /**
     * Registra una nueva parada o vehículo reutilizando un tipo ya existente en
     * el caché.
     *
     * @param unitCode código único de la unidad o parada
     * @param x        coordenada horizontal
     * @param y        coordenada vertical
     * @param typeKey  clave del tipo existente
     * @return parada creada de solo lectura en el mapa
     */
    IMapStop addStopWithExistingType(String unitCode, double x, double y,
            String typeKey);

    /**
     * Actualiza la posición de una unidad existente en el mapa.
     *
     * @param unitCode código de la unidad a mover
     * @param newX     nueva coordenada X
     * @param newY     nueva coordenada Y
     */
    void updateStopPosition(String unitCode, double newX, double newY);

    /**
     * Retorna una vista inmutable de solo lectura de las paradas registradas.
     *
     * @return lista inmutable de elementos registrados
     */
    List<IMapStop> getStops();

    /**
     * Retorna los tipos Flyweight únicos actualmente en caché.
     *
     * @return lista de tipos únicos
     */
    List<IStopType> getUniqueTypes();

    /**
     * Calcula las estadísticas de uso de memoria entre paradas creadas y tipos
     * únicos.
     *
     * @return resumen estadístico de compartición Flyweight
     */
    MemoryStats getMemoryStats();
}
