package co.edu.udistrital.flyweight.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Implementación del tablero de monitoreo de flota y paradas que coordina el
 * registro de elementos {@link MapStop} usando una fábrica
 * {@link IStopTypeFactory}.
 */
public class FleetMap implements IFleetMap {

    private static final double PERCENTAGE_SCALE = 100.0;

    private final IStopTypeFactory typeFactory;
    private final Map<String, MapStop> stopsByUnitCode = new HashMap<>();
    private final List<IMapStop> orderedStops = new ArrayList<>();
    private final List<IMapStop> unmodifiableStops =
            Collections.unmodifiableList(orderedStops);

    /**
     * Construye un mapa de flota inyectando la fábrica de tipos Flyweight.
     *
     * @param typeFactory fábrica encargada de gestionar el caché de tipos
     *                    compartidos
     * @throws IllegalArgumentException si {@code typeFactory} es nula
     */
    public FleetMap(IStopTypeFactory typeFactory) {
        if (typeFactory == null) {
            throw new IllegalArgumentException(
                    "La fábrica de tipos (IStopTypeFactory) no puede ser nula.");
        }

        this.typeFactory = typeFactory;
    }

    @Override
    public IMapStop addStop(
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
        double validX = ModelValidator.requireFinite(x, "x");
        double validY = ModelValidator.requireFinite(y, "y");

        IStopType sharedType = typeFactory.getStopType(
                typeKey,
                category,
                iconName,
                lineColor,
                standardCapacity);

        return registerStop(normalizedCode, validX, validY, sharedType);
    }

    @Override
    public IMapStop addStopWithExistingType(
            String unitCode,
            double x,
            double y,
            String typeKey) {
        String normalizedCode = normalizeUnitCode(unitCode);

        ensureUnitCodeAvailable(normalizedCode);
        double validX = ModelValidator.requireFinite(x, "x");
        double validY = ModelValidator.requireFinite(y, "y");
        IStopType sharedType = typeFactory.getRegisteredType(typeKey);

        return registerStop(normalizedCode, validX, validY, sharedType);
    }

    @Override
    public void updateStopPosition(String unitCode, double newX, double newY) {
        String normalizedCode = normalizeUnitCode(unitCode);
        MapStop stop = stopsByUnitCode.get(normalizedCode);

        if (stop == null) {
            throw new IllegalArgumentException(
                    "No se encontró ninguna parada o vehículo con el código '"
                    + normalizedCode + "'.");
        }
        stop.updatePosition(newX, newY);
    }

    @Override
    public List<IMapStop> getStops() {
        return unmodifiableStops;
    }

    @Override
    public List<IStopType> getUniqueTypes() {
        return typeFactory.getRegisteredTypes();
    }

    @Override
    public MemoryStats getMemoryStats() {
        int totalStops = stopsByUnitCode.size();

        Set<IStopType> distinctTypes = Collections.newSetFromMap(
                new IdentityHashMap<>());
        for (MapStop stop : stopsByUnitCode.values()) {
            distinctTypes.add(stop.getStopType());
        }
        int uniqueTypes = distinctTypes.size();
        int reusedReferences = Math.max(0, totalStops - uniqueTypes);
        double reductionPercentage = totalStops == 0
                ? 0.0
                : (reusedReferences * PERCENTAGE_SCALE) / totalStops;
        return new MemoryStats(
                totalStops,
                uniqueTypes,
                reusedReferences,
                reductionPercentage);
    }

    /**
     * Crea e indexa una parada en el mapa asociándola a su tipo compartido.
     */
    private IMapStop registerStop(
            String normalizedCode,
            double x,
            double y,
            IStopType sharedType) {
        MapStop stop = new MapStop(normalizedCode, x, y, sharedType);
        stopsByUnitCode.put(normalizedCode, stop);
        orderedStops.add(stop);
        return stop;
    }

    /**
     * Valida y normaliza a mayúsculas el código único de una unidad.
     */
    private String normalizeUnitCode(String unitCode) {
        return ModelValidator.requireNonBlank(unitCode, "código de unidad")
                .toUpperCase(Locale.ROOT);
    }

    /**
     * Verifica que el código unitario no esté ocupado en el mapa actual.
     */
    private void ensureUnitCodeAvailable(String normalizedCode) {
        if (stopsByUnitCode.containsKey(normalizedCode)) {
            throw new IllegalStateException(
                    "Ya existe una parada o vehículo registrado con el código '"
                    + normalizedCode + "'.");
        }
    }
}
