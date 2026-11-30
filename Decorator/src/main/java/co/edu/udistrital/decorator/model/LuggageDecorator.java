package co.edu.udistrital.decorator.model;

/**
 * Decorador concreto que agrega el recargo por equipaje en ruta troncal o
 * hacia el aeropuerto.
 */
public class LuggageDecorator extends TripDecorator {

    private static final String ADDON_DESCRIPTION = "Equipaje en ruta troncal/aeropuerto";
    private final double surcharge;

    /**
     * Crea un decorador de equipaje sobre el viaje indicado.
     *
     * @param wrappedTrip viaje urbano a decorar
     * @param surcharge monto del recargo por equipaje
     */
    public LuggageDecorator(UrbanTrip wrappedTrip, double surcharge) {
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
