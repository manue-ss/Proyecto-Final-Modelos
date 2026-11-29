// Archivo: Uber.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

/**
 * Elemento concreto interno (package-private) que representa un vehículo de servicio Uber.
 */
class Uber extends AbstractVehicle {

    Uber(String licensePlate, double tankCapacity, double currentFuel, int wornWheels) {
        this(licensePlate, tankCapacity, currentFuel, wornWheels, null);
    }

    Uber(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            WheelSpec wheelSpec) {

        super(
                licensePlate,
                tankCapacity,
                currentFuel,
                AppConfig.getInt("vehicle.uber.wheels"),
                wornWheels,
                AppConfig.getString("fuel.uber.specification"),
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
