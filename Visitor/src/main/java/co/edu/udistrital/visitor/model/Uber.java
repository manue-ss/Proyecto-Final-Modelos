package co.edu.udistrital.visitor.model;

/**
 * Elemento concreto del patrón Visitor que representa un automóvil de
 * plataforma Uber, diferenciando motorización convencional o híbrida.
 */
public class Uber extends Vehicle {

    private final boolean hybrid;

    /**
     * Construye un vehículo Uber validando sus invariantes físicas y
     * compatibilidad de llanta.
     *
     * @param licensePlate placa del automóvil
     * @param tankCapacity capacidad del tanque en galones
     * @param currentFuel  combustible actual en galones
     * @param totalWheels  número total de ruedas del automóvil
     * @param wornWheels   ruedas desgastadas
     * @param hybrid       {@code true} si cuenta con motorización híbrida
     * @param wheelSpec    especificación de llanta compatible
     * @param epsilon      tolerancia numérica positiva para combustible
     */
    public Uber(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int totalWheels,
            int wornWheels,
            boolean hybrid,
            WheelSpec wheelSpec,
            double epsilon) {

        super(
                licensePlate,
                tankCapacity,
                currentFuel,
                totalWheels,
                wornWheels,
                epsilon,
                wheelSpec
        );
        this.hybrid = hybrid;
    }

    /**
     * Indica si el vehículo posee motorización híbrida.
     *
     * @return {@code true} si es híbrido
     */
    public boolean isHybrid() {
        return hybrid;
    }

    @Override
    public ServiceReceipt accept(IVehicleVisitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException(
                    "El visitante no puede ser nulo.");
        }
        return visitor.visit(this);
    }

    @Override
    public VehicleSnapshot toSnapshot() {
        return buildSnapshot(hybrid, 0);
    }
}
