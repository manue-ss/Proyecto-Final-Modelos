package co.edu.udistrital.visitor.model;

/**
 * Elemento concreto del patrón Visitor que representa un bus de transporte
 * público, diferenciando entre bus estándar y articulado.
 */
public class Bus extends Vehicle {

    private final boolean articulated;

    /**
     * Construye un bus validando sus invariantes físicas y compatibilidad de
     * llanta.
     *
     * @param licensePlate placa del bus
     * @param tankCapacity capacidad del tanque en galones
     * @param currentFuel  combustible actual en galones
     * @param totalWheels  número total de ruedas del bus
     * @param wornWheels   ruedas desgastadas
     * @param articulated  {@code true} si es bus articulado
     * @param wheelSpec    especificación de llanta compatible
     * @param epsilon      tolerancia numérica positiva para combustible
     */
    public Bus(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int totalWheels,
            int wornWheels,
            boolean articulated,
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
        this.articulated = articulated;
    }

    /**
     * Indica si el bus pertenece a la flota articulada.
     *
     * @return {@code true} si es articulado
     */
    public boolean isArticulated() {
        return articulated;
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
        return buildSnapshot(articulated, 0);
    }
}
