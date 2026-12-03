package co.edu.udistrital.decorator.model;

/**
 * Rol {@code ConcreteDecorator} del patrón GoF Decorator: agrega el recargo por
 * servicio nocturno en rutas urbanas.
 */
public class NightServiceDecorator extends TripDecorator {

    private final double surcharge;

    /**
     * Crea un decorador de servicio nocturno sobre el viaje indicado.
     *
     * @param wrappedTrip viaje urbano a decorar
     * @param surcharge   monto del recargo nocturno (finito y mayor o igual a
     *                    cero)
     * @throws IllegalArgumentException si {@code wrappedTrip} es nulo o
     *                                  {@code surcharge} es negativo/inválido
     */
    public NightServiceDecorator(UrbanTrip wrappedTrip, double surcharge) {
        super(wrappedTrip);
        this.surcharge = validateSurcharge(surcharge,
                TripAddon.NIGHT_SERVICE.getDisplayName());
    }

    @Override
    public double getCost() {
        return super.getCost() + surcharge;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + "
                + TripAddon.NIGHT_SERVICE.getDisplayName();
    }
}
