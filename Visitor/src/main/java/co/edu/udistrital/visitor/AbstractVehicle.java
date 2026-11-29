// Archivo: AbstractVehicle.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import java.util.Locale;

/**
 * Clase abstracta interna (package-private) que encapsula el estado común y protege
 * las invariantes de negocio de cualquier vehículo.
 */
abstract class AbstractVehicle implements IVehicle {

    private final String licensePlate;
    private final double tankCapacity;
    private double currentFuel;
    private final int totalWheels;
    private int wornWheels;
    private final String fuelSpecification;
    private WheelSpec wheelSpec;

    protected AbstractVehicle(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int totalWheels,
            int wornWheels,
            String fuelSpecification,
            WheelSpec wheelSpec) {

        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa del vehículo no puede ser nula ni vacía.");
        }
        if (tankCapacity <= 0) {
            throw new IllegalArgumentException("La capacidad del tanque debe ser mayor que cero.");
        }
        if (currentFuel < 0 || currentFuel > tankCapacity) {
            throw new IllegalArgumentException(
                    "El combustible actual debe estar entre 0 y la capacidad del tanque ("
                            + tankCapacity + " gal).");
        }
        if (totalWheels <= 0) {
            throw new IllegalArgumentException("La cantidad total de ruedas debe ser mayor que cero.");
        }
        if (wornWheels < 0 || wornWheels > totalWheels) {
            throw new IllegalArgumentException(
                    "Las ruedas desgastadas deben estar entre 0 y " + totalWheels + ".");
        }
        if (fuelSpecification == null || fuelSpecification.trim().isEmpty()) {
            throw new IllegalArgumentException("La especificación de combustible no puede ser nula ni vacía.");
        }

        this.licensePlate = licensePlate.trim().toUpperCase();
        this.tankCapacity = tankCapacity;
        this.currentFuel = currentFuel;
        this.totalWheels = totalWheels;
        this.wornWheels = wornWheels;
        this.fuelSpecification = fuelSpecification.trim();

        WheelSpec resolvedWheel = (wheelSpec != null)
                ? wheelSpec
                : WheelRegistry.getDefaultWheelForVehicleType(getVehicleType());
        setWheelSpec(resolvedWheel);
    }

    @Override
    public final String getVehicleType() {
        return getClass().getSimpleName();
    }

    @Override
    public void loadFuel(double gallons) {
        double epsilon = AppConfig.getDouble("vehicle.epsilon");
        if (gallons <= 0) {
            throw new IllegalArgumentException("La cantidad de galones a suministrar debe ser mayor que cero.");
        }
        if (currentFuel + gallons > tankCapacity + epsilon) {
            throw new IllegalArgumentException("El suministro excede la capacidad disponible del tanque.");
        }
        this.currentFuel = Math.min(tankCapacity, this.currentFuel + gallons);
    }

    @Override
    public void replaceWornWheels(int wheelsToReplace) {
        if (wheelsToReplace <= 0) {
            throw new IllegalArgumentException("La cantidad de ruedas a reemplazar debe ser mayor que cero.");
        }
        if (wheelsToReplace > wornWheels) {
            throw new IllegalArgumentException("No se pueden reemplazar más ruedas de las que están desgastadas.");
        }
        this.wornWheels -= wheelsToReplace;
    }

    @Override
    public String getLicensePlate() {
        return licensePlate;
    }

    @Override
    public String getFuelSpecification() {
        return fuelSpecification;
    }

    @Override
    public double getTankCapacity() {
        return tankCapacity;
    }

    @Override
    public double getCurrentFuel() {
        return currentFuel;
    }

    @Override
    public double getMissingFuel() {
        double epsilon = AppConfig.getDouble("vehicle.epsilon");
        double missing = tankCapacity - currentFuel;
        return missing < epsilon ? 0.0 : missing;
    }

    @Override
    public int getTotalWheels() {
        return totalWheels;
    }

    @Override
    public int getWornWheels() {
        return wornWheels;
    }

    @Override
    public WheelSpec getWheelSpec() {
        return wheelSpec;
    }

    @Override
    public final void setWheelSpec(WheelSpec wheelSpec) {
        if (wheelSpec == null) {
            throw new IllegalArgumentException("La especificación de llanta no puede ser nula.");
        }
        if (!wheelSpec.isCompatibleWith(getVehicleType())) {
            throw new IllegalArgumentException(
                    "La llanta '" + wheelSpec.getName() + "' (" + wheelSpec.getVehicleType()
                            + ") no es compatible con un vehículo de tipo " + getVehicleType() + ".");
        }
        this.wheelSpec = wheelSpec;
    }

    @Override
    public String toString() {
        String delimiter = AppConfig.getLineDelimiter();
        return "Tipo: " + getVehicleType()
                + delimiter + "Placa: " + licensePlate
                + delimiter + String.format(Locale.US, "Combustible: %.2f / %.2f gal", currentFuel, tankCapacity)
                + delimiter + "Ruedas desgastadas: " + wornWheels + " / " + totalWheels
                + delimiter + "Llanta equipada: " + wheelSpec.getName();
    }
}
