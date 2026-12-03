package co.edu.udistrital.proxy;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class RouteCatalogProxy implements RouteCatalog {

    public static final String SUPERVISOR_ROLE = "SUPERVISOR";
    public static final String PASSENGER_ROLE = "PASSENGER";

    private final RealRouteCatalog realCatalog;
    private final Map<String, String> cacheByRoute = new HashMap<>();
    private int cacheHits;

    public RouteCatalogProxy(RealRouteCatalog realCatalog) {
        if (realCatalog == null) {
            throw new IllegalArgumentException("El catalogo real no puede ser nulo.");
        }
        this.realCatalog = realCatalog;
    }

    @Override
    public String getRouteInfo(String routeCode) {
        String normalizedCode = validateRouteCode(routeCode);
        if (cacheByRoute.containsKey(normalizedCode)) {
            cacheHits++;
            return cacheByRoute.get(normalizedCode) + FIELD_DELIMITER + "Cache: HIT";
        }
        String info = realCatalog.getRouteInfo(normalizedCode);
        cacheByRoute.put(normalizedCode, info);
        return info + FIELD_DELIMITER + "Cache: MISS";
    }

    @Override
    public String updateFare(String routeCode, double newFare, String role) {
        String normalizedCode = validateRouteCode(routeCode);
        String normalizedRole = validateRole(role);
        if (newFare <= 0) {
            throw new IllegalArgumentException("La nueva tarifa debe ser mayor que cero.");
        }
        if (!SUPERVISOR_ROLE.equals(normalizedRole)) {
            throw new SecurityException(
                    "Acceso denegado: el rol '" + normalizedRole + "' no tiene permiso para actualizar tarifas."
            );
        }
        String result = realCatalog.updateFare(normalizedCode, newFare, normalizedRole);
        cacheByRoute.remove(normalizedCode);
        return result;
    }

    public int getCacheHits() {
        return cacheHits;
    }

    public void clearCache() {
        cacheByRoute.clear();
    }

    private static String validateRouteCode(String routeCode) {
        if (routeCode == null || routeCode.isBlank()) {
            throw new IllegalArgumentException("El codigo de ruta no puede ser nulo o vacio.");
        }
        return routeCode.trim().toUpperCase(Locale.ROOT);
    }

    private static String validateRole(String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("El rol del usuario no puede ser nulo o vacio.");
        }
        return role.trim().toUpperCase(Locale.ROOT);
    }
}