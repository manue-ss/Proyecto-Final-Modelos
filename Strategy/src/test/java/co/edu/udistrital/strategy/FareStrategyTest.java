package co.edu.udistrital.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias JUnit 5 para verificar el calculo exacto en las tres
 * estrategias, el cambio dinamico sobre el mismo contexto, la extensibilidad
 * OCP con una estrategia stub y los errores con estrategia nula o distancia
 * negativa.
 */
public class FareStrategyTest {

    /**
     * Verifica el calculo exacto en {@link DistanceFareStrategy},
     * {@link ZoneFareStrategy} y {@link FlatFareStrategy}.
     */
    @Test
    public void testExactCalculationAcrossAllThreeStrategies() {
        FareStrategy distance = new DistanceFareStrategy(1800.0, 250.0);
        FareStrategy zones = new ZoneFareStrategy(1500.0);
        FareStrategy flat = new FlatFareStrategy(2200.0);

        assertEquals(3800.0, distance.calculateFare(8.0, 2), 0.001);
        assertEquals(3000.0, zones.calculateFare(8.0, 2), 0.001);
        assertEquals(2200.0, flat.calculateFare(8.0, 2), 0.001);
    }

    /**
     * Verifica el cambio dinamico de estrategia sobre el mismo contexto
     * {@link FareCalculator}.
     */
    @Test
    public void testDynamicStrategySwitchingOnSameContext() {
        FareCalculator calculator = new FareCalculator(new DistanceFareStrategy(1800.0, 250.0));
        assertEquals(4300.0, calculator.computeFare(10.0, 3), 0.001);

        calculator.setStrategy(new ZoneFareStrategy(1500.0));
        assertEquals(4500.0, calculator.computeFare(10.0, 3), 0.001);

        calculator.setStrategy(new FlatFareStrategy(2200.0));
        assertEquals(2200.0, calculator.computeFare(10.0, 3), 0.001);
    }

    /**
     * Verifica el Principio Abierto/Cerrado (OCP) inyectando una estrategia
     * stub sin modificar {@link FareCalculator}.
     */
    @Test
    public void testOpenClosedPrincipleWithStubStrategy() {
        FareStrategy peakHourStub = new FareStrategy() {
            @Override
            public double calculateFare(double distanceKm, int zones) {
                return 3200.0 + (zones * 500.0);
            }

            @Override
            public String getStrategyName() {
                return "HORA_PICO_STUB";
            }
        };

        FareCalculator calculator = new FareCalculator(peakHourStub);
        assertEquals(4200.0, calculator.computeFare(5.0, 2), 0.001);
    }

    /**
     * Verifica que estrategia nula o distancia negativa lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullStrategyOrNegativeDistanceThrowsIllegalArgumentException() {
        FareCalculator calculator = new FareCalculator();
        assertThrows(IllegalArgumentException.class, () -> new FareCalculator(null));
        assertThrows(IllegalArgumentException.class, () -> calculator.setStrategy(null));
        assertThrows(IllegalArgumentException.class, () -> calculator.computeFare(-1.0, 1));
    }
}