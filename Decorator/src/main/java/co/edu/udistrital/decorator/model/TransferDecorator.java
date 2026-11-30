package co.edu.udistrital.decorator.model;

/**
 * Decorador concreto que agrega el recargo por transbordo integrado en el
 * sistema de transporte público.
 */
public class TransferDecorator extends TripDecorator {

    private static final String ADDON_DESCRIPTION = "Transbordo integrado";
    private final double surcharge;

    /**
     * Crea un decorador de transbordo integrado sobre el viaje indicado.
     *
     * @param wrappedTrip viaje urbano a decorar
     * @param surcharge monto del recargo por transbordo
     */
    public TransferDecorator(UrbanTrip wrappedTrip, double surcharge) {
        super(wrappedTrip);
        this.surcharge = validateSurcharge(surcharge, ADDON_DESCRIPTION);
    }

    @Override
    public double getCost() {
        return super.getCost() + surcharge;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + " + ADDON_DESCRIPTION;
    }
}
