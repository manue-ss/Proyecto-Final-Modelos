// Archivo: WheelSpec.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import java.util.Locale;

/**
 * Entidad de valor interna (package-private) que representa una especificación de llanta
 * registrada en el sistema.
 */
final class WheelSpec {

    private final String vehicleType;
    private final String name;
    private final double unitPrice;

    WheelSpec(String vehicleType, String name, double unitPrice) {
        if (vehicleType == null || vehicleType.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de vehículo compatible de la llanta no puede ser vacío.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la llanta no puede ser nulo ni vacío.");
        }
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("El precio unitario de la llanta debe ser mayor que cero.");
        }
        this.vehicleType = vehicleType.trim();
        this.name = name.trim();
        this.unitPrice = unitPrice;
    }

    String getVehicleType() {
        return vehicleType;
    }

    String getName() {
        return name;
    }

    double getUnitPrice() {
        return unitPrice;
    }

    boolean isCompatibleWith(String targetVehicleType) {
        return targetVehicleType != null && vehicleType.equalsIgnoreCase(targetVehicleType.trim());
    }

    @Override
    public String toString() {
        String delimiter = AppConfig.getLineDelimiter();
        return "TipoVehiculo: " + vehicleType
                + delimiter + "Llanta: " + name
                + delimiter + String.format(Locale.US, "PrecioUnitario: $%.2f", unitPrice);
    }
}
