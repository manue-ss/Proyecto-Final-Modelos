package co.edu.udistrital.iterator.view;

/**
 * Datos de presentación inmutables de una parada para la capa de vista.
 *
 * @param code código identificador de la parada
 * @param name nombre descriptivo de la parada
 * @param zone zona o sector del corredor
 * @param accessiblePmr indica si es accesible para movilidad reducida (PMR)
 */
public record StopViewData(
        String code, String name, String zone, boolean accessiblePmr) {

    /**
     * Valida que los campos textuales de presentación no sean nulos ni vacíos.
     *
     * @throws IllegalArgumentException si código, nombre o zona son inválidos
     */
    public StopViewData {
        code = requireNonBlank(
                code, "El código de la parada no puede ser nulo ni vacío.");
        name = requireNonBlank(
                name, "El nombre de la parada no puede ser nulo ni vacío.");
        zone = requireNonBlank(
                zone, "La zona de la parada no puede ser nula ni vacía.");
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.strip();
    }
}
