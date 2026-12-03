package co.edu.udistrital.visitor.model;

/**
 * Especificación inmutable de una llanta disponible en el catálogo.
 *
 * @param vehicleType tipo de vehículo compatible con la llanta
 * @param name        referencia comercial de la llanta
 * @param unitPrice   precio unitario mayor que cero
 */
public record WheelSpec(String vehicleType, String name, double unitPrice) {

    /**
     * Valida y normaliza los atributos de la especificación de llanta.
     */
    public WheelSpec {
        if (vehicleType == null || vehicleType.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de vehículo compatible de la llanta no puede "
                            + "ser nulo ni vacío.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la llanta no puede ser nulo ni vacío.");
        }
        if (!Double.isFinite(unitPrice) || unitPrice <= 0) {
            throw new IllegalArgumentException(
                    "El precio unitario debe ser un número finito mayor "
                            + "que cero.");
        }
        vehicleType = vehicleType.strip();
        name = name.strip();
    }

    /**
     * Indica si esta especificación de llanta es compatible con el tipo de
     * vehículo consultado.
     *
     * @param targetType tipo de vehículo a comprobar
     * @return {@code true} si coincide sin distinguir mayúsculas
     */
    public boolean isCompatibleWith(String targetType) {
        return targetType != null
                && vehicleType.equalsIgnoreCase(targetType.strip());
    }
}
