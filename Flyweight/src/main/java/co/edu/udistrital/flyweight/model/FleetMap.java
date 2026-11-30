package co.edu.udistrital.flyweight.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Implementación del tablero de monitoreo de flota y paradas que coordina
 * el registro de elementos {@link MapStop} usando una fábrica {@link IStopTypeFactory}.
 */
public class FleetMap implements IFleetMap {

    private static final double PERCENTAGE_SCALE = 100.0;

    private final IStopTypeFactory typeFactory;
    private final Map<String, MapStop> stopsByUnitCode = new LinkedHashMap<>();

    /**
     * Construye un mapa de flota inyectando la fábrica de tipos Flyweight.
     *
     * @param typeFactory fábrica encargada de gestionar el caché de tipos compartidos
     * @throws IllegalArgumentException si {@code typeFactory} es nula
     */
    public FleetMap(IStopTypeFactory typeFactory) {
        if (typeFactory == null) {
            throw new IllegalArgumentException("La fábrica de tipos (IStopTypeFactory) no puede ser nula.");
        }
        this.typeFactory = typeFactory;
    }

    @Override
    public MapStop addStop(
            String unitCode,
            double x,
            double y,
            String typeKey,
            String category,
            String iconName,
            String lineColor,
            int standardCapacity) {
        String normalizedCode = normalizeUnitCode(unitCode);
        ensureUnitCodeAvailable(normalizedCode);
        IStopType sharedType = typeFactory.getStopType(
                typeKey,
                category,
                iconName,
                lineColor,
                standardCapacity);
        return registerStop(normalizedCode, x, y, sharedType);
    }

    @Override
    public MapStop addStopWithExistingType(String unitCode, double x, double y, String typeKey) {
        String normalizedCode = normalizeUnitCode(unitCode);
        ensureUnitCodeAvailable(normalizedCode);
        IStopType sharedType = typeFactory.getRegisteredType(typeKey);
        return registerStop(normalizedCode, x, y, sharedType);
    }

    @Override
    public void updateStopPosition(String unitCode, double newX, double newY) {
        String normalizedCode = normalizeUnitCode(unitCode);
        MapStop stop = stopsByUnitCode.get(normalizedCode);
        if (stop == null) {
            throw new IllegalArgumentException(
                    "No se encontró ninguna parada o vehículo con el código '" + normalizedCode + "'.");
        }
        stop.updatePosition(newX, newY);
    }

    @Override
    public List<MapStop> getStops() {
        return List.copyOf(stopsByUnitCode.values());
    }

    @Override
    public List<IStopType> getUniqueTypes() {
        return typeFactory.getRegisteredTypes();
    }

    @Override
    public MemoryStats getMemoryStats() {
        int totalStops = stopsByUnitCode.size();
        int uniqueTypes = typeFactory.getUniqueTypeCount();
        int reusedReferences = Math.max(0, totalStops - uniqueTypes);
        double reductionPercentage = totalStops == 0
                ? 0.0
                : (reusedReferences * PERCENTAGE_SCALE) / totalStops;
        return new MemoryStats(totalStops, uniqueTypes, reusedReferences, reductionPercentage);
    }

    private MapStop registerStop(String normalizedCode, double x, double y, IStopType sharedType) {
        MapStop stop = new MapStop(normalizedCode, x, y, sharedType);
        stopsByUnitCode.put(normalizedCode, stop);
        return stop;
    }

    private String normalizeUnitCode(String unitCode) {
        return ModelValidator.requireNonBlank(unitCode, "código de unidad").toUpperCase(Locale.ROOT);
    }

    private void ensureUnitCodeAvailable(String normalizedCode) {
        if (stopsByUnitCode.containsKey(normalizedCode)) {
            throw new IllegalStateException(
                    "Ya existe una parada o vehículo registrado con el código '" + normalizedCode + "'.");
        }
    }
}
