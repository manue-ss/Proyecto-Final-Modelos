package co.edu.udistrital.flyweight.model;

/**
 * DTO inmutable con las métricas de aprovechamiento de memoria del patrón
 * Flyweight.
 *
 * @param totalStops          total de paradas o vehículos registrados en el
 *                            mapa
 * @param uniqueTypes         cantidad de instancias únicas de {@link IStopType}
 *                            en caché
 * @param reusedReferences    número de referencias compartidas reutilizadas
 * @param reductionPercentage porcentaje de reducción de instancias frente al
 *                            modelo sin compartir
 */
public record MemoryStats(int totalStops, int uniqueTypes, int reusedReferences,
        double reductionPercentage) {

}
