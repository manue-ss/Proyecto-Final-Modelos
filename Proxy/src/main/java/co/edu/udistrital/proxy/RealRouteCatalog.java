package co.edu.udistrital.proxy;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Implementacion real y costosa del catalogo maestro de rutas y tarifas que
 * simula consultas y escrituras sobre la base central.
 */
public class RealRouteCatalog implements RouteCatalog {

    private final Map<String, Double> faresByRoute = new HashMap<>();
    private final Map<String, String> routeNamesByCode = new HashMap<>();
    private int centralReadCount;
    private int centralWriteCount;

    /**
     * Construye el catalogo central inicializando rutas de ejemplo.
     */
    public RealRouteCatalog() {
        faresByRoute.put("T12", 2950.0);
        routeNamesByCode.put("T12", "Portal Norte - Sur");

        faresByRoute.put("A60", 2950.0);
        routeNamesByCode.put("A60", "Calle 80 - Centro");

        faresByRoute.put("ALIM-01", 1450.0);
        routeNamesByCode.put("ALIM-01", "Alimentador Suba");
    }

    /**
     * {@inheritDoc}
     * <p>
     * Incrementa el contador de lecturas directas a la base central.
     * </p>
     */
    @Override
    public String getRouteInfo(String routeCode) {
        String normalizedCode = validateRouteCode(routeCode);
        if (!faresByRoute.containsKey(normalizedCode)) {
            throw new IllegalArgumentException("Ruta no encontrada en el catalogo central: " + normalizedCode);
        }
        centralReadCount++;
        String routeName = routeNamesByCode.get(normalizedCode);
        double fare = faresByRoute.get(normalizedCode);
        return "Ruta: " + normalizedCode
                + FIELD_DELIMITER + "Nombre: " + routeName
                + FIELD_DELIMITER + "Tarifa: $" + String.format(Locale.ROOT, "%.0f", fare)
                + FIELD_DELIMITER + "Origen: BASE_CENTRAL";
    }

    /**
     * {@inheritDoc}
     * <p>
     * Actualiza la tarifa en el catalogo central e incrementa el contador de
     * escrituras.
     * </p>
     */
    @Override
    public String updateFare(String routeCode, double newFare, String role) {
        String normalizedCode = validateRouteCode(routeCode);
        validateRole(role);
        if (newFare <= 0) {
            throw new IllegalArgumentException("La nueva tarifa debe ser mayor que cero.");
        }
        if (!faresByRoute.containsKey(normalizedCode)) {
            throw new IllegalArgumentException("Ruta no encontrada en el catalogo central: " + normalizedCode);
        }
        faresByRoute.put(normalizedCode, newFare);
        centralWriteCount++;
        return "Estado: TARIFA_ACTUALIZADA"
                + FIELD_DELIMITER + "Ruta: " + normalizedCode
                + FIELD_DELIMITER + "Nueva Tarifa: $" + String.format(Locale.ROOT, "%.0f", newFare)
                + FIELD_DELIMITER + "Rol: " + role.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Obtiene el numero total de lecturas ejecutadas sobre la base central.
     *
     * @return cantidad de lecturas en base central
     */
    public int getCentralReadCount() {
        return centralReadCount;
    }

    /**
     * Obtiene el numero total de escrituras ejecutadas sobre la base central.
     *
     * @return cantidad de escrituras en base central
     */
    public int getCentralWriteCount() {
        return centralWriteCount;
    }

    /**
     * Valida y normaliza el codigo de ruta.
     *
     * @param routeCode codigo de ruta
     * @return codigo normalizado en mayusculas
     * @throws IllegalArgumentException si es nulo o vacio
     */
    private static String validateRouteCode(String routeCode) {
        if (routeCode == null || routeCode.isBlank()) {
            throw new IllegalArgumentException("El codigo de ruta no puede ser nulo o vacio.");
        }
        return routeCode.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Valida que el rol no sea nulo ni este en blanco.
     *
     * @param role rol del usuario
     * @throws IllegalArgumentException si es nulo o vacio
     */
    private static void validateRole(String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("El rol del usuario no puede ser nulo o vacio.");
        }
    }
}