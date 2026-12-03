package co.edu.udistrital.visitor.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Catálogo en memoria de especificaciones de llantas agrupadas por nombre de
 * clase del vehículo, sin estado estático global.
 */
public final class WheelRegistry {

    private final Map<String, Map<String, WheelSpec>> wheelsByType;

    /**
     * Construye el catálogo a partir de una lista inicial de especificaciones.
     *
     * @param initialWheels lista inicial de llantas desde configuración
     */
    public WheelRegistry(List<WheelSpec> initialWheels) {
        if (initialWheels == null || initialWheels.isEmpty()) {
            throw new IllegalArgumentException(
                    "La lista inicial de llantas no puede ser nula ni vacía.");
        }
        this.wheelsByType = new LinkedHashMap<>();
        for (WheelSpec spec : initialWheels) {
            if (spec == null) {
                throw new IllegalArgumentException(
                        "Ninguna especificación inicial de llanta puede ser "
                                + "nula.");
            }
            addOrReplace(spec);
        }
    }

    public WheelSpec registerWheel(
            String vehicleType, String wheelName, double unitPrice) {
        return addOrReplace(new WheelSpec(vehicleType, wheelName, unitPrice));
    }

    public List<WheelSpec> getWheelsForVehicleType(String vehicleType) {
        return List.copyOf(requireEntries(vehicleType).values());
    }

    public WheelSpec getDefaultWheelForVehicleType(String vehicleType) {
        return requireEntries(vehicleType).values().iterator().next();
    }

    public WheelSpec findWheelForVehicleType(
            String vehicleType, String wheelName) {
        if (wheelName == null || wheelName.isBlank()) {
            return getDefaultWheelForVehicleType(vehicleType);
        }
        String targetName = wheelName.strip();
        WheelSpec found = requireEntries(vehicleType)
                .get(normalizeKey(targetName));
        if (found == null) {
            throw new IllegalArgumentException(
                    "La llanta '" + targetName
                            + "' no está registrada para el tipo de vehículo "
                            + vehicleType + ".");
        }
        return found;
    }

    private WheelSpec addOrReplace(WheelSpec spec) {
        Map<String, WheelSpec> entries = wheelsByType.computeIfAbsent(
                normalizeKey(spec.vehicleType()),
                k -> new LinkedHashMap<>());
        entries.put(normalizeKey(spec.name()), spec);
        return spec;
    }

    private Map<String, WheelSpec> requireEntries(String vehicleType) {
        if (vehicleType == null || vehicleType.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de vehículo no puede ser nulo ni estar vacío.");
        }
        Map<String, WheelSpec> entries =
                wheelsByType.get(normalizeKey(vehicleType));
        if (entries == null || entries.isEmpty()) {
            throw new IllegalArgumentException(
                    "No hay llantas registradas en el sistema para el tipo de "
                            + "vehículo: " + vehicleType);
        }
        return entries;
    }

    private static String normalizeKey(String value) {
        return value.strip().toLowerCase(Locale.ROOT);
    }
}
