package co.edu.udistrital.decorator.model;

/**
 * Rol {@code ConcreteDecorator} del patrón GoF Decorator: agrega el recargo por
 * transbordo integrado en el sistema de transporte público.
 */
public class TransferDecorator extends TripDecorator {

    private final double surcharge;

    /**
     * Crea un decorador de transbordo integrado sobre el viaje indicado.
     *
     * @param wrappedTrip viaje urbano a decorar
     * @param surcharge   monto del recargo por transbordo (finito y mayor o
     *                    igual a cero)
     * @throws IllegalArgumentException si {@code wrappedTrip} es nulo o
     *                                  {@code surcharge} es negativo/inválido
     */
    public TransferDecorator(UrbanTrip wrappedTrip, double surcharge) {
        super(wrappedTrip);
        this.surcharge = validateSurcharge(surcharge,
                TripAddon.TRANSFER.getDisplayName());
    }

    @Override
    public double getCost() {
        return super.getCost() + surcharge;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + " 
                + TripAddon.TRANSFER.getDisplayName();
    }
}
