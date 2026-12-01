package co.edu.udistrital.decorator.model;

/**
 * Rol {@code Decorator} abstracto del patrón GoF Decorator: envuelve un
 * {@link UrbanTrip} para agregar recargos y detalles sin modificar la base.
 */
public abstract class TripDecorator implements UrbanTrip {

    /**
     * Referencia al componente {@link UrbanTrip} envuelto por este decorador.
     */
    protected final UrbanTrip wrappedTrip;

    /**
     * Envuelve un componente de viaje urbano existente.
     *
     * @param wrappedTrip viaje urbano a decorar
     * @throws IllegalArgumentException si el componente envuelto es nulo
     */
    protected TripDecorator(UrbanTrip wrappedTrip) {
        if (wrappedTrip == null) {
            throw new IllegalArgumentException(
                    "El viaje envuelto no puede ser nulo.");
        }
        this.wrappedTrip = wrappedTrip;
    }

    /**
     * Valida que un monto de recargo sea finito y no negativo.
     *
     * @param surcharge monto del recargo a validar
     * @param label     nombre descriptivo del recargo para el mensaje de error
     * @return monto validado
     * @throws IllegalArgumentException si el recargo es negativo o no finito
     */
    protected static double validateSurcharge(double surcharge, String label) {
        if (Double.isNaN(surcharge) || Double.isInfinite(surcharge)
                || surcharge < 0.0) {
            throw new IllegalArgumentException("El recargo por " + label
                    + " no puede ser negativo ni inválido.");
        }

        return surcharge;
    }

    @Override
    public double getCost() {
        return wrappedTrip.getCost();
    }

    @Override
    public String getDescription() {
        return wrappedTrip.getDescription();
    }
}
