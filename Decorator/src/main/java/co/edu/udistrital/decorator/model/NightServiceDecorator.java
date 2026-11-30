package co.edu.udistrital.decorator.model;

/**
 * Decorador concreto que agrega el recargo por servicio nocturno en rutas
 * urbanas.
 */
public class NightServiceDecorator extends TripDecorator {

    private static final String ADDON_DESCRIPTION = "Servicio nocturno";
    private final double surcharge;

    /**
     * Crea un decorador de servicio nocturno sobre el viaje indicado.
     *
     * @param wrappedTrip viaje urbano a decorar
     * @param surcharge monto del recargo nocturno
     */
    public NightServiceDecorator(UrbanTrip wrappedTrip, double surcharge) {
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
