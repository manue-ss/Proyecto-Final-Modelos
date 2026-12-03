package co.edu.udistrital.strategy;

import java.util.Locale;

/**
 * Estrategia concreta de cobro por zonas atravesadas: calcula la tarifa segun
 * el numero de zonas (minimo 1 zona cobrada si el viaje tiene distancia o
 * zonas positivas, o 0 si ambos son cero).
 */
public class ZoneFareStrategy implements FareStrategy {

    private final double ratePerZone;

    /**
     * Crea una estrategia por zonas con valor por defecto de $1500 por zona.
     */
    public ZoneFareStrategy() {
        this(1500.0);
    }

    /**
     * Crea una estrategia por zonas con el valor por zona indicado.
     *
     * @param ratePerZone valor por zona atravesada (no negativo)
     * @throws IllegalArgumentException si {@code ratePerZone < 0}
     */
    public ZoneFareStrategy(double ratePerZone) {
        if (ratePerZone < 0) {
            throw new IllegalArgumentException("El valor por zona no puede ser negativo.");
        }
        this.ratePerZone = ratePerZone;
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
        int effectiveZones = (zones == 0 && distanceKm > 0) ? 1 : zones;
        return effectiveZones * ratePerZone;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStrategyName() {
        return "TARIFA_POR_ZONAS ($" + String.format(Locale.ROOT, "%.0f", ratePerZone) + "/zona)";
    }
}