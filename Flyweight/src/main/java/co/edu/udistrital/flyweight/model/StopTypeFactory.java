package co.edu.udistrital.flyweight.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * FlyweightFactory que mantiene un caché de instancias {@link StopType}
 * compartidas para evitar la duplicación de estado intrínseco en memoria.
 */
public class StopTypeFactory implements IStopTypeFactory {

    private final Map<String, IStopType> cache = new LinkedHashMap<>();

    @Override
    public IStopType getStopType(String key, String category, String iconName,
            String lineColor, int standardCapacity) {
        String normalizedKey = normalizeKey(key);
        IStopType existing = cache.get(normalizedKey);

        if (existing != null) {
            return existing;
        }

        IStopType created = new StopType(normalizedKey, category, iconName,
                lineColor, standardCapacity);
        cache.put(normalizedKey, created);
        return created;
    }

    @Override
    public IStopType getRegisteredType(String key) {
        String normalizedKey = normalizeKey(key);
        IStopType existing = cache.get(normalizedKey);
        if (existing == null) {
            throw new IllegalArgumentException(
                    "No existe un tipo de parada o vehículo registrado con la clave '"
                    + normalizedKey + "'.");
        }

        return existing;
    }

    @Override
    public boolean containsType(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }

        return cache.containsKey(normalizeKey(key));
    }

    @Override
    public int getUniqueTypeCount() {
        return cache.size();
    }

    @Override
    public List<IStopType> getRegisteredTypes() {
        return List.copyOf(cache.values());
    }

    /**
     * Valida y normaliza a mayúsculas la clave de búsqueda en el caché.
     */
    private String normalizeKey(String key) {
        return ModelValidator.requireNonBlank(key,
                "clave de tipo").toUpperCase(Locale.ROOT);
    }
}
