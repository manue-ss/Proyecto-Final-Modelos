package co.edu.udistrital.visitor.model;

import java.util.Locale;

/**
 * Elemento abstracto del patrón Visitor que encapsula el estado común,
 * protege las invariantes de negocio y habilita el doble despacho sobre
 * vehículos.
 */
public abstract class Vehicle {

    private final String licensePlate;
    private final double tankCapacity;
    private double currentFuel;
    private final int totalWheels;
    private int wornWheels;
    private final double epsilon;
    private final WheelSpec wheelSpec;

    /**
     * Construye un vehículo validando sus invariantes físicas y llanta.
     *
     * @param licensePlate placa única del vehículo
     * @param tankCapacity capacidad máxima del tanque en galones
     * @param currentFuel  combustible inicial en galones
     * @param totalWheels  cantidad total de ruedas del vehículo
     * @param wornWheels   cantidad de ruedas desgastadas
     * @param epsilon      tolerancia numérica positiva para combustible
     * @param wheelSpec    especificación de llanta compatible
     */
    protected Vehicle(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int totalWheels,
            int wornWheels,
            double epsilon,
            WheelSpec wheelSpec) {

        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException(
                    "La placa del vehículo no puede ser nula ni vacía.");
        }
        if (!Double.isFinite(tankCapacity) || tankCapacity <= 0) {
            throw new IllegalArgumentException(
                    "La capacidad del tanque debe ser un número finito mayor "
                            + "que cero.");
        }
        if (!Double.isFinite(currentFuel)
                || currentFuel < 0
                || currentFuel > tankCapacity) {
            throw new IllegalArgumentException(
                    "El combustible actual debe ser un número finito entre 0 "
                            + "y " + tankCapacity + " galones.");
        }
        if (totalWheels <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad total de ruedas debe ser mayor que cero.");
        }
        if (wornWheels < 0 || wornWheels > totalWheels) {
            throw new IllegalArgumentException(
                    "Las ruedas desgastadas deben estar entre 0 y "
                            + totalWheels + ".");
        }
        if (!Double.isFinite(epsilon) || epsilon <= 0) {
            throw new IllegalArgumentException(
                    "La tolerancia numérica epsilon debe ser finita y mayor "
                            + "que cero.");
        }
        if (wheelSpec == null) {
            throw new IllegalArgumentException(
                    "La especificación de llanta no puede ser nula.");
        }
        String vehicleType = getClass().getSimpleName();
        if (!wheelSpec.isCompatibleWith(vehicleType)) {
            throw new IllegalArgumentException(
                    "La llanta '" + wheelSpec.name()
                            + "' no es compatible con " + vehicleType + ".");
        }

        this.licensePlate = licensePlate.strip().toUpperCase(Locale.ROOT);
        this.tankCapacity = tankCapacity;
        this.currentFuel = currentFuel;
        this.totalWheels = totalWheels;
        this.wornWheels = wornWheels;
        this.epsilon = epsilon;
        this.wheelSpec = wheelSpec;
    }

    /**
     * Acepta un visitante y redirige la ejecución a su sobrecarga específica.
     *
     * @param visitor operación visitante a ejecutar
     * @return comprobante tipado del resultado
     */
    public abstract ServiceReceipt accept(IVehicleVisitor visitor);

    /**
     * Genera una instantánea inmutable del estado actual del vehículo.
     *
     * @return instantánea tipada
     */
    public abstract VehicleSnapshot toSnapshot();

    /**
     * Suministra combustible al tanque validando límites físicos.
     *
     * @param gallons cantidad de galones a cargar
     */
    public void loadFuel(double gallons) {
        if (!Double.isFinite(gallons) || gallons <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de galones a suministrar debe ser finita y "
                            + "mayor que cero.");
        }
        if (currentFuel + gallons > tankCapacity + epsilon) {
            throw new IllegalArgumentException(
                    "El suministro excede la capacidad disponible del tanque.");
        }
        this.currentFuel = Math.min(tankCapacity, this.currentFuel + gallons);
    }

    /**
     * Reemplaza la cantidad indicada de ruedas desgastadas.
     *
     * @param wheelsToReplace cantidad de ruedas a sustituir
     */
    public void replaceWornWheels(int wheelsToReplace) {
        if (wheelsToReplace <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de ruedas a reemplazar debe ser mayor que "
                            + "cero.");
        }
        if (wheelsToReplace > wornWheels) {
            throw new IllegalArgumentException(
                    "No se pueden reemplazar más ruedas de las que están "
                            + "desgastadas.");
        }
        this.wornWheels -= wheelsToReplace;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getVehicleType() {
        return getClass().getSimpleName();
    }

    public double getTankCapacity() {
        return tankCapacity;
    }

    public double getCurrentFuel() {
        return currentFuel;
    }

    public double getMissingFuel() {
        double missing = tankCapacity - currentFuel;
        return missing < epsilon ? 0.0 : missing;
    }

    public int getTotalWheels() {
        return totalWheels;
    }

    public int getWornWheels() {
        return wornWheels;
    }

    public WheelSpec getWheelSpec() {
        return wheelSpec;
    }

    protected VehicleSnapshot buildSnapshot(
            boolean specialVariant, int displacementCc) {
        return new VehicleSnapshot(
                getVehicleType(),
                licensePlate,
                currentFuel,
                tankCapacity,
                wornWheels,
                totalWheels,
                wheelSpec,
                specialVariant,
                displacementCc
        );
    }
}
