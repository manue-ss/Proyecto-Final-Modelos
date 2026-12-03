package co.edu.udistrital.decorator.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias del modelo Decorator para el cálculo dinámico de tarifas.
 */
class TripDecoratorTest {

    private static final double BASE_FARE = 3200.0;
    private static final double TRANSFER_SURCHARGE = 800.0;
    private static final double LUGGAGE_SURCHARGE = 1500.0;
    private static final double NIGHT_SURCHARGE = 1200.0;
    private static final double DELTA = 0.001;

    @Test
    void baseTripWithoutDecoratorsReturnsBaseFareAndDescription() {
        UrbanTrip trip = new BasicTrip("B12 Troncal", BASE_FARE);

        assertEquals(BASE_FARE, trip.getCost(), DELTA);
        assertEquals("Pasaje urbano base (Ruta B12 Troncal)", trip.getDescription());
    }

    @Test
    void stackingTwoAndThreeDecoratorsAccumulatesCostAndDescription() {
        UrbanTrip base = new BasicTrip("K86 Aeropuerto", BASE_FARE);
        UrbanTrip twoDecorators = new LuggageDecorator(
                new TransferDecorator(base, TRANSFER_SURCHARGE),
                LUGGAGE_SURCHARGE
        );

        assertEquals(BASE_FARE + TRANSFER_SURCHARGE + LUGGAGE_SURCHARGE, twoDecorators.getCost(), DELTA);
        assertTrue(twoDecorators.getDescription().contains("Pasaje urbano base (Ruta K86 Aeropuerto)"));
        assertTrue(twoDecorators.getDescription().contains(TripAddon.TRANSFER.getDisplayName()));
        assertTrue(twoDecorators.getDescription().contains(TripAddon.LUGGAGE.getDisplayName()));

        UrbanTrip threeDecorators = new NightServiceDecorator(twoDecorators, NIGHT_SURCHARGE);
        assertEquals(
                BASE_FARE + TRANSFER_SURCHARGE + LUGGAGE_SURCHARGE + NIGHT_SURCHARGE,
                threeDecorators.getCost(),
                DELTA
        );
        assertTrue(threeDecorators.getDescription().contains(TripAddon.NIGHT_SERVICE.getDisplayName()));
    }

    @Test
    void decoratorCostIsCommutativeRegardlessOfWrappingOrder() {
        UrbanTrip orderA = new NightServiceDecorator(
                new LuggageDecorator(
                        new TransferDecorator(new BasicTrip("T01", BASE_FARE), TRANSFER_SURCHARGE),
                        LUGGAGE_SURCHARGE
                ),
                NIGHT_SURCHARGE
        );

        UrbanTrip orderB = new TransferDecorator(
                new NightServiceDecorator(
                        new LuggageDecorator(new BasicTrip("T01", BASE_FARE), LUGGAGE_SURCHARGE),
                        NIGHT_SURCHARGE
                ),
                TRANSFER_SURCHARGE
        );

        assertEquals(orderA.getCost(), orderB.getCost(), DELTA);
        assertNotEquals(orderA.getDescription(), orderB.getDescription());
    }

    @Test
    void nullComponentThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new TransferDecorator(null, TRANSFER_SURCHARGE));
        assertThrows(IllegalArgumentException.class, () -> new LuggageDecorator(null, LUGGAGE_SURCHARGE));
        assertThrows(IllegalArgumentException.class, () -> new NightServiceDecorator(null, NIGHT_SURCHARGE));
    }

    @Test
    void negativeOrInvalidBaseFareAndSurchargesThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new BasicTrip("B12", -1.0));
        assertThrows(IllegalArgumentException.class, () -> new BasicTrip("B12", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new BasicTrip("   ", BASE_FARE));
        assertThrows(IllegalArgumentException.class, () -> new BasicTrip(null, BASE_FARE));

        UrbanTrip base = new BasicTrip("B12", BASE_FARE);
        assertThrows(IllegalArgumentException.class, () -> new TransferDecorator(base, -50.0));
        assertThrows(IllegalArgumentException.class, () -> new LuggageDecorator(base, Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> new NightServiceDecorator(base, -10.0));
    }

    @Test
    void openClosedPrincipleAllowsCustomDecoratorStubWithoutModifyingModel() {
        UrbanTrip base = new BasicTrip("E05 Expreso", BASE_FARE);
        UrbanTrip decoratedWithStub = new ExpressLaneDecoratorStub(
                new TransferDecorator(base, TRANSFER_SURCHARGE),
                500.0
        );

        assertEquals(BASE_FARE + TRANSFER_SURCHARGE + 500.0, decoratedWithStub.getCost(), DELTA);
        assertTrue(decoratedWithStub.getDescription().endsWith(" + Carril expreso (stub)"));
    }

    private static final class ExpressLaneDecoratorStub extends TripDecorator {

        private final double extraFare;

        private ExpressLaneDecoratorStub(UrbanTrip wrappedTrip, double extraFare) {
            super(wrappedTrip);
            this.extraFare = extraFare;
        }

        @Override
        public double getCost() {
            return super.getCost() + extraFare;
        }

        @Override
        public String getDescription() {
            return super.getDescription() + " + Carril expreso (stub)";
        }
    }
}
