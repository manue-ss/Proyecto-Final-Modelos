package co.edu.udistrital.decorator.model;

/**
 * Rol {@code ConcreteDecorator} del patrón GoF Decorator: agrega el recargo por
 * equipaje en ruta troncal o hacia el aeropuerto.
 */
public class LuggageDecorator extends TripDecorator {

    private final double surcharge;

    /**
     * Crea un decorador de equipaje sobre el viaje indicado.
     *
     * @param wrappedTrip viaje urbano a decorar
     * @param surcharge   monto del recargo por equipaje (finito y mayor o igual
     *                    a cero)
     * @throws IllegalArgumentException si {@code wrappedTrip} es nulo o
     *                                  {@code surcharge} es negativo/inválido
     */
    public LuggageDecorator(UrbanTrip wrappedTrip, double surcharge) {
        super(wrappedTrip);
        this.surcharge = validateSurcharge(surcharge,
                TripAddon.LUGGAGE.getDisplayName());
    }

    @Override
    public double getCost() {
        return super.getCost() + surcharge;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + "
                + TripAddon.LUGGAGE.getDisplayName();
    }
}
