package co.edu.udistrital.strategy;

import java.util.Locale;

/**
 * Contexto del patron Strategy que liquida la tarifa de un viaje urbano
 * delegando el calculo a una {@link FareStrategy} intercambiable en caliente.
 */
public class FareCalculator {

    private FareStrategy strategy;

    /**
     * Crea una calculadora de tarifas con {@link DistanceFareStrategy} por
     * defecto.
     */
    public FareCalculator() {
        this(new DistanceFareStrategy());
    }

    /**
     * Crea una calculadora de tarifas con la estrategia indicada.
     *
     * @param strategy estrategia inicial de calculo (no nula)
     * @throws IllegalArgumentException si {@code strategy} es nula
     */
    public FareCalculator(FareStrategy strategy) {
        setStrategy(strategy);
    }

    /**
     * Cambia en caliente la estrategia de calculo de tarifa.
     *
     * @param strategy nueva estrategia de tarifa (no nula)
     * @throws IllegalArgumentException si {@code strategy} es nula
     */
    public void setStrategy(FareStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("La estrategia de tarifa no puede ser nula.");
        }
        this.strategy = strategy;
    }

    /**
     * Obtiene la estrategia de tarifa configurada actualmente.
     *
     * @return estrategia activa
     */
    public FareStrategy getStrategy() {
        return strategy;
    }

    /**
     * Calcula el valor numerico de la tarifa usando la estrategia activa.
     *
     * @param distanceKm distancia recorrida en kilometros (mayor o igual a cero)
     * @param zones      zonas atravesadas (mayor o igual a cero)
     * @return tarifa calculada en pesos
     * @throws IllegalArgumentException si {@code distanceKm < 0} o
     *                                  {@code zones < 0}
     */
    public double computeFare(double distanceKm, int zones) {
        return strategy.calculateFare(distanceKm, zones);
    }

    /**
     * Calcula la tarifa y devuelve un resumen crudo delimitado por
     * {@link FareStrategy#FIELD_DELIMITER}.
     *
     * @param distanceKm distancia recorrida en kilometros
     * @param zones      zonas atravesadas
     * @return cadena cruda sin saltos de linea
     */
    public String calculateRawSummary(double distanceKm, int zones) {
        double amount = computeFare(distanceKm, zones);
        return "Estrategia: " + strategy.getStrategyName()
                + FareStrategy.FIELD_DELIMITER + "Distancia: " + String.format(Locale.ROOT, "%.2f", distanceKm) + " km"
                + FareStrategy.FIELD_DELIMITER + "Zonas: " + zones
                + FareStrategy.FIELD_DELIMITER + "Tarifa Total: $" + String.format(Locale.ROOT, "%.0f", amount);
    }
}