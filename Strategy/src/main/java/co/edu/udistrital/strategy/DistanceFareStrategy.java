package co.edu.udistrital.strategy;

import java.util.Locale;

/**
 * Estrategia concreta de cobro por distancia recorrida: aplica una tarifa
 * base mas un valor por kilometro.
 */
public class DistanceFareStrategy implements FareStrategy {

    private final double baseFare;
    private final double ratePerKm;

    /**
     * Crea una estrategia por distancia con los valores por defecto del
     * sistema urbano.
     */
    public DistanceFareStrategy() {
        this(1800.0, 250.0);
    }

    /**
     * Crea una estrategia por distancia personalizada.
     *
     * @param baseFare  tarifa base inicial (no negativa)
     * @param ratePerKm valor por kilometro recorrido (no negativo)
     * @throws IllegalArgumentException si algun parametro es negativo
     */
    public DistanceFareStrategy(double baseFare, double ratePerKm) {
        if (baseFare < 0 || ratePerKm < 0) {
            throw new IllegalArgumentException("La tarifa base y el valor por km no pueden ser negativos.");
        }
        this.baseFare = baseFare;
        this.ratePerKm = ratePerKm;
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
        return baseFare + (distanceKm * ratePerKm);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStrategyName() {
        return "TARIFA_POR_DISTANCIA (base $" + String.format(Locale.ROOT, "%.0f", baseFare)
                + " + $" + String.format(Locale.ROOT, "%.0f", ratePerKm) + "/km)";
    }
}