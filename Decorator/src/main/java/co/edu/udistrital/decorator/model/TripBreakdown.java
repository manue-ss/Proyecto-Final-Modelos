package co.edu.udistrital.decorator.model;

import java.util.List;

/**
 * DTO inmutable con el desglose completo de la tarifa calculada para un viaje.
 *
 * @param routeName nombre de la ruta urbana
 * @param baseFare tarifa base inicial del trayecto
 * @param activeAddons lista inmutable de adicionales aplicados
 * @param description descripción acumulada generada por la cadena de decoradores
 * @param totalCost costo total acumulado del viaje
 */
public record TripBreakdown(
        String routeName,
        double baseFare,
        List<TripAddon> activeAddons,
        String description,
        double totalCost) {

    /**
     * Copia defensivamente la lista de adicionales para garantizar inmutabilidad.
     */
    public TripBreakdown {
        activeAddons = activeAddons == null ? List.of() : List.copyOf(activeAddons);
    }
}
