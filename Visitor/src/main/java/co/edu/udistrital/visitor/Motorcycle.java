// Archivo: Motorcycle.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

/**
 * Elemento concreto interno (package-private) que representa una Motocicleta.
 */
class Motorcycle extends AbstractVehicle {

    Motorcycle(String licensePlate, double tankCapacity, double currentFuel, int wornWheels) {
        this(licensePlate, tankCapacity, currentFuel, wornWheels, null);
    }

    Motorcycle(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            WheelSpec wheelSpec) {

        super(
                licensePlate,
                tankCapacity,
                currentFuel,
                AppConfig.getInt("vehicle.motorcycle.wheels"),
                wornWheels,
                AppConfig.getString("fuel.motorcycle.specification"),
                wheelSpec
        );
    }

    @Override
    public String accept(IVehicleVisitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("El visitante no puede ser nulo.");
        }
        return visitor.visit(this);
    }
}
