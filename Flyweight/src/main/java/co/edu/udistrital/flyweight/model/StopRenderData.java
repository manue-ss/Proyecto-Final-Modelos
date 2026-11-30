package co.edu.udistrital.flyweight.model;

/**
 * DTO inmutable con los datos combinados (intrínsecos y extrínsecos)
 * necesarios para representar una parada o vehículo en el mapa.
 *
 * @param unitCode código único de la unidad o parada
 * @param x coordenada horizontal
 * @param y coordenada vertical
 * @param typeKey clave del tipo Flyweight compartido
 * @param category categoría operativa del tipo
 * @param iconName nombre del ícono asociado
 * @param lineColor color de la línea
 * @param standardCapacity capacidad estándar de pasajeros
 */
public record StopRenderData(
        String unitCode,
        double x,
        double y,
        String typeKey,
        String category,
        String iconName,
        String lineColor,
        int standardCapacity) {
}
