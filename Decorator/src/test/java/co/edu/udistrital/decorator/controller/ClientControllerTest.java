package co.edu.udistrital.decorator.controller;

import co.edu.udistrital.decorator.ConfigLoader;
import co.edu.udistrital.decorator.model.FareConfig;
import co.edu.udistrital.decorator.model.TripAddon;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de caja negra del controlador {@link Client} con doble de salida en
 * memoria y parámetros tarifarios inyectados.
 */
class ClientControllerTest {

    private static final double DELTA = 0.001;

    private FareConfig config;
    private InMemoryTripOutput output;
    private Client client;

    @BeforeEach
    void setUp() {
        config = new FareConfig(3200.0, 800.0, 1500.0, 1200.0);
        output = new InMemoryTripOutput();
        client = new Client(config, output);
    }

    @Test
    void initialStateHasNoActiveTripAndReportsControlledErrorOnToggle() {
        assertTrue(client.getCurrentSummary().isEmpty());

        client.toggleTransfer();

        assertEquals(1, output.errors.size());
        assertTrue(output.summaries.isEmpty());
    }

    @Test
    void startDefaultTripAndToggleAddonsUpdatesBreakdownLive() {
        client.startDefaultTrip("A10");

        TripSummary initial = client.getCurrentSummary().orElseThrow();
        assertEquals("A10", initial.routeName());
        assertEquals(3200.0, initial.totalCost(), DELTA);
        assertTrue(initial.activeAddonNames().isEmpty());

        client.toggleTransfer();
        client.toggleLuggage();

        TripSummary withTwo = client.getCurrentSummary().orElseThrow();
        assertEquals(5500.0, withTwo.totalCost(), DELTA);
        assertEquals(2, withTwo.activeAddonNames().size());
        assertTrue(withTwo.hasAddon(client.getTransferLabel()));
        assertTrue(withTwo.hasAddon(client.getLuggageLabel()));
        assertFalse(withTwo.hasAddon(client.getNightServiceLabel()));

        client.toggleTransfer();
        TripSummary afterDisable = client.getCurrentSummary().orElseThrow();
        assertEquals(4700.0, afterDisable.totalCost(), DELTA);
        assertEquals(List.of(TripAddon.LUGGAGE.getDisplayName()), afterDisable.activeAddonNames());

        client.clearAddons();
        TripSummary cleared = client.getCurrentSummary().orElseThrow();
        assertEquals(3200.0, cleared.totalCost(), DELTA);
        assertTrue(cleared.activeAddonNames().isEmpty());
    }

    @Test
    void invalidTripParametersReportControlledErrorWithoutCorruptingState() {
        client.startTrip("B12", 3000.0);
        client.toggleNightService();

        client.startTrip("   ", 3000.0);
        client.startTrip("B12", -500.0);

        assertEquals(2, output.errors.size());
        TripSummary preserved = client.getCurrentSummary().orElseThrow();
        assertEquals(4200.0, preserved.totalCost(), DELTA);
    }

    @Test
    void showTariffRatesAndDefaultConfigLoaderWorkProperly() {
        client.showTariffRates();
        assertEquals(1, output.rates.size());
        assertEquals(config.defaultBaseFare(), output.rates.getFirst().defaultBaseFare(), DELTA);
        assertEquals(3, output.rates.getFirst().surcharges().size());

        FareConfig loaded = ConfigLoader.loadDefault();
        assertTrue(loaded.defaultBaseFare() >= 0.0);
        assertTrue(loaded.transferSurcharge() >= 0.0);
    }

    @Test
    void dtoValidationRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new TripSummary(" ", 100.0, List.of(), "desc", 100.0));
        assertThrows(IllegalArgumentException.class,
                () -> new TripSummary("R1", -1.0, List.of(), "desc", 100.0));
        assertThrows(IllegalArgumentException.class,
                () -> new FareRates(-1.0, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new FareRates.AddonRate(" ", 100.0));
    }

    private static final class InMemoryTripOutput implements ITripOutput {

        private final List<FareRates> rates = new ArrayList<>();
        private final List<TripSummary> summaries = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override
        public void showFareRates(FareRates fareRates) {
            rates.add(fareRates);
        }

        @Override
        public void showTripSummary(TripSummary summary) {
            summaries.add(summary);
        }

        @Override
        public void showError(String errorMessage) {
            errors.add(errorMessage);
        }
    }
}
