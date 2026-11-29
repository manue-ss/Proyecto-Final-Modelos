// Archivo: Bus.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

/**
 * Elemento concreto interno (package-private) que representa un Bus de transporte.
 */
class Bus extends AbstractVehicle {

    Bus(String licensePlate, double tankCapacity, double currentFuel, int wornWheels) {
        this(licensePlate, tankCapacity, currentFuel, wornWheels, null);
    }

    Bus(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            WheelSpec wheelSpec) {

        super(
                licensePlate,
                tankCapacity,
                currentFuel,
                AppConfig.getInt("vehicle.bus.wheels"),
                wornWheels,
                AppConfig.getString("fuel.bus.specification"),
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
