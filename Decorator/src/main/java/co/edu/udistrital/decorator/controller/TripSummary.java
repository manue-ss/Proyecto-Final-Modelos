package co.edu.udistrital.decorator.controller;

import java.util.List;

/**
 * DTO de salida del controlador con el desglose del viaje urbano para la vista,
 * evitando acoplamiento con el modelo.
 *
 * @param routeName        nombre de la ruta urbana
 * @param baseFare         tarifa base del viaje
 * @param activeAddonNames nombres legibles de los adicionales activos
 * @param description      descripción acumulada por la cadena de decoradores
 * @param totalCost        costo total acumulado del viaje
 */
public record TripSummary(
        String routeName,
        double baseFare,
        List<String> activeAddonNames,
        String description,
        double totalCost) {

    /**
     * Valida invariantes del resumen y copia defensivamente los adicionales.
     *
     * @throws IllegalArgumentException si la ruta o descripción son nulas/vacías
     *                                  o si algún monto es negativo/inválido
     */
    public TripSummary {
        if (routeName == null || routeName.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la ruta no puede ser nulo ni vacío.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "La descripción del viaje no puede ser nula ni vacía.");
        }
        validateAmount(baseFare, "tarifa base");
        validateAmount(totalCost, "costo total");
        activeAddonNames = activeAddonNames == null 
                ? List.of() : List.copyOf(activeAddonNames);
    }

    /**
     * Indica si un adicional se encuentra activo según su nombre legible.
     *
     * @param addonName nombre del adicional a consultar
     *
     * @return {@code true} si el adicional está presente en el resumen
     */
    public boolean hasAddon(String addonName) {
        return addonName != null && activeAddonNames.contains(addonName);
    }

    private static void validateAmount(double amount, String field) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0.0) {
            throw new IllegalArgumentException("El valor de " + field 
                    + " no puede ser negativo ni inválido.");
        }
    }
}
