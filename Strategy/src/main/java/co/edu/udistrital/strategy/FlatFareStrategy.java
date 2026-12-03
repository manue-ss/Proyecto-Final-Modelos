package co.edu.udistrital.strategy;

import java.util.Locale;

/**
 * Estrategia concreta de tarifa plana promocional: cobra un valor fijo por
 * viaje cuando la distancia es mayor que cero.
 */
public class FlatFareStrategy implements FareStrategy {

    private final double flatFare;

    /**
     * Crea una estrategia de tarifa plana promocional con valor por defecto de
     * $2200.
     */
    public FlatFareStrategy() {
        this(2200.0);
    }

    /**
     * Crea una estrategia de tarifa plana con el valor fijo indicado.
     *
     * @param flatFare tarifa plana promocional (no negativa)
     * @throws IllegalArgumentException si {@code flatFare < 0}
     */
    public FlatFareStrategy(double flatFare) {
        if (flatFare < 0) {
            throw new IllegalArgumentException("La tarifa plana no puede ser negativa.");
        }
        this.flatFare = flatFare;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double calculateFare(double distanceKm, int zones) {
        if (distanceKm < 0) {
            throw new IllegalArgumentException("La distancia no puede ser menor que cero.");
        }
        if (zones < 0) {
            throw new IllegalArgumentException("El numero de zonas no puede ser negativo.");
        }
        if (distanceKm == 0 && zones == 0) {
            return 0.0;
        }
        return flatFare;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStrategyName() {
        return "TARIFA_PLANA_PROMOCIONAL ($" + String.format(Locale.ROOT, "%.0f", flatFare) + ")";
    }
}