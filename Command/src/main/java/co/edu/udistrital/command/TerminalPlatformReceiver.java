package co.edu.udistrital.command;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Receptor del patron Command que mantiene el estado actual de asignacion de
 * rutas por anden y los desvios temporales activos en la terminal.
 */
public class TerminalPlatformReceiver {

    private final Map<String, String> routeByPlatform = new LinkedHashMap<>();
    private final Map<String, String> detourByPlatform = new LinkedHashMap<>();

    /**
     * Crea el receptor inicializando algunos andenes base sin ruta asignada ni
     * desvio activo.
     */
    public TerminalPlatformReceiver() {
        routeByPlatform.put("ANDEN-1", "SIN_RUTA");
        routeByPlatform.put("ANDEN-2", "SIN_RUTA");
        routeByPlatform.put("ANDEN-3", "SIN_RUTA");

        detourByPlatform.put("ANDEN-1", "NINGUNO");
        detourByPlatform.put("ANDEN-2", "NINGUNO");
        detourByPlatform.put("ANDEN-3", "NINGUNO");
    }

    /**
     * Asigna una ruta a un anden y devuelve el valor anterior de ruta en ese
     * anden para permitir su restauracion.
     *
     * @param platformId identificador del anden (no nulo ni vacio)
     * @param routeCode  codigo de ruta a asignar (no nulo ni vacio)
     * @return ruta previa asignada al anden
     * @throws IllegalArgumentException si {@code platformId} o {@code routeCode}
     *                                  es nulo o esta en blanco
     */
    public String assignRouteToPlatform(String platformId, String routeCode) {
        String normalizedPlatform = validateNonBlank(platformId, "Identificador de anden").toUpperCase();
        String normalizedRoute = validateNonBlank(routeCode, "Codigo de ruta").toUpperCase();
        String previousRoute = routeByPlatform.getOrDefault(normalizedPlatform, "SIN_RUTA");
        routeByPlatform.put(normalizedPlatform, normalizedRoute);
        detourByPlatform.putIfAbsent(normalizedPlatform, "NINGUNO");
        return previousRoute;
    }

    /**
     * Restaura un valor previo de ruta sobre un anden.
     *
     * @param platformId    identificador del anden
     * @param previousRoute ruta previa a restaurar
     */
    public void restorePlatformRoute(String platformId, String previousRoute) {
        String normalizedPlatform = validateNonBlank(platformId, "Identificador de anden").toUpperCase();
        String routeToRestore = (previousRoute == null || previousRoute.isBlank()) ? "SIN_RUTA" : previousRoute.trim();
        routeByPlatform.put(normalizedPlatform, routeToRestore);
    }

    /**
     * Activa o actualiza un desvio temporal en un anden y devuelve el desvio
     * previo para permitir revertirlo.
     *
     * @param platformId  identificador del anden (no nulo ni vacio)
     * @param detourRoute descripcion o codigo del desvio (no nulo ni vacio)
     * @return desvio previo registrado para el anden
     * @throws IllegalArgumentException si {@code platformId} o {@code detourRoute}
     *                                  es nulo o esta en blanco
     */
    public String setPlatformDetour(String platformId, String detourRoute) {
        String normalizedPlatform = validateNonBlank(platformId, "Identificador de anden").toUpperCase();
        String normalizedDetour = validateNonBlank(detourRoute, "Desvio temporal").toUpperCase();
        String previousDetour = detourByPlatform.getOrDefault(normalizedPlatform, "NINGUNO");
        detourByPlatform.put(normalizedPlatform, normalizedDetour);
        routeByPlatform.putIfAbsent(normalizedPlatform, "SIN_RUTA");
        return previousDetour;
    }

    /**
     * Restaura un desvio previo sobre un anden.
     *
     * @param platformId     identificador del anden
     * @param previousDetour desvio previo a restaurar
     */
    public void restorePlatformDetour(String platformId, String previousDetour) {
        String normalizedPlatform = validateNonBlank(platformId, "Identificador de anden").toUpperCase();
        String detourToRestore = (previousDetour == null || previousDetour.isBlank()) ? "NINGUNO" : previousDetour.trim();
        detourByPlatform.put(normalizedPlatform, detourToRestore);
    }

    /**
     * Obtiene la ruta asignada actualmente a un anden.
     *
     * @param platformId identificador del anden
     * @return ruta actual o {@code "SIN_RUTA"}
     */
    public String getRouteForPlatform(String platformId) {
        if (platformId == null || platformId.isBlank()) {
            return "SIN_RUTA";
        }
        return routeByPlatform.getOrDefault(platformId.trim().toUpperCase(), "SIN_RUTA");
    }

    /**
     * Obtiene el desvio activo actualmente en un anden.
     *
     * @param platformId identificador del anden
     * @return desvio actual o {@code "NINGUNO"}
     */
    public String getDetourForPlatform(String platformId) {
        if (platformId == null || platformId.isBlank()) {
            return "NINGUNO";
        }
        return detourByPlatform.getOrDefault(platformId.trim().toUpperCase(), "NINGUNO");
    }

    /**
     * Obtiene una vista inmodificable del mapa de rutas por anden.
     *
     * @return mapa inmodificable de anden a ruta
     */
    public Map<String, String> getRouteByPlatform() {
        return Collections.unmodifiableMap(routeByPlatform);
    }

    /**
     * Obtiene una vista inmodificable del mapa de desvios por anden.
     *
     * @return mapa inmodificable de anden a desvio
     */
    public Map<String, String> getDetourByPlatform() {
        return Collections.unmodifiableMap(detourByPlatform);
    }

    /**
     * Construye una representacion cruda delimitada del estado de todos los
     * andenes.
     *
     * @return estado crudo delimitado por {@link TransitCommand#FIELD_DELIMITER}
     */
    public String toRawStateString() {
        StringBuilder sb = new StringBuilder("Estado Andenes");
        for (Map.Entry<String, String> entry : routeByPlatform.entrySet()) {
            String platform = entry.getKey();
            String route = entry.getValue();
            String detour = detourByPlatform.getOrDefault(platform, "NINGUNO");
            sb.append(TransitCommand.FIELD_DELIMITER)
                    .append(platform)
                    .append(" [Ruta: ").append(route)
                    .append(" | Desvio: ").append(detour).append("]");
        }
        return sb.toString();
    }

    /**
     * Valida que una cadena no sea nula ni este en blanco.
     *
     * @param value     valor a validar
     * @param fieldName nombre del campo para el mensaje de error
     * @return valor recortado
     * @throws IllegalArgumentException si el valor es nulo o vacio
     */
    private static String validateNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " no puede ser nulo o vacio.");
        }
        return value.trim();
    }
}