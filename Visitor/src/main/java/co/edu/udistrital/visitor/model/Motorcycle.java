package co.edu.udistrital.visitor.model;

/**
 * Elemento concreto del patrón Visitor que representa una motocicleta
 * identificada por su cilindraje.
 */
public class Motorcycle extends Vehicle {

    private final int engineDisplacementCc;

    /**
     * Construye una motocicleta validando su cilindraje y compatibilidad de
     * llanta.
     *
     * @param licensePlate         placa de la motocicleta
     * @param tankCapacity         capacidad del tanque en galones
     * @param currentFuel          combustible actual en galones
     * @param totalWheels          número total de ruedas de la motocicleta
     * @param wornWheels           ruedas desgastadas
     * @param engineDisplacementCc cilindraje en centímetros cúbicos
     * @param wheelSpec            especificación de llanta compatible
     * @param epsilon              tolerancia numérica positiva
     */
    public Motorcycle(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int totalWheels,
            int wornWheels,
            int engineDisplacementCc,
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
        if (engineDisplacementCc <= 0) {
            throw new IllegalArgumentException(
                    "El cilindraje de la motocicleta debe ser mayor que cero "
                            + "cc.");
        }
        this.engineDisplacementCc = engineDisplacementCc;
    }

    /**
     * Obtiene el cilindraje del motor en centímetros cúbicos.
     *
     * @return cilindraje en cc
     */
    public int getEngineDisplacementCc() {
        return engineDisplacementCc;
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
        return buildSnapshot(false, engineDisplacementCc);
    }
}
