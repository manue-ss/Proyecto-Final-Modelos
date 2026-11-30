package co.edu.udistrital.decorator.controller;

import co.edu.udistrital.decorator.FareConfigLoader;
import co.edu.udistrital.decorator.model.FareConfig;
import co.edu.udistrital.decorator.model.TripAddon;
import co.edu.udistrital.decorator.model.TripBreakdown;
import co.edu.udistrital.decorator.view.ITripOutput;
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
        assertTrue(client.getCurrentBreakdown().isEmpty());

        client.toggleAddon(TripAddon.TRANSFER);

        assertEquals(1, output.errors.size());
        assertTrue(output.breakdowns.isEmpty());
    }

    @Test
    void startDefaultTripAndToggleAddonsUpdatesBreakdownLive() {
        client.startDefaultTrip("A10");

        TripBreakdown initial = client.getCurrentBreakdown().orElseThrow();
        assertEquals("A10", initial.routeName());
        assertEquals(3200.0, initial.totalCost(), DELTA);
        assertTrue(initial.activeAddons().isEmpty());

        client.toggleAddon(TripAddon.TRANSFER);
        client.toggleAddon(TripAddon.LUGGAGE);

        TripBreakdown withTwo = client.getCurrentBreakdown().orElseThrow();
        assertEquals(5500.0, withTwo.totalCost(), DELTA);
        assertEquals(2, withTwo.activeAddons().size());

        client.toggleAddon(TripAddon.TRANSFER);
        TripBreakdown afterDisable = client.getCurrentBreakdown().orElseThrow();
        assertEquals(4700.0, afterDisable.totalCost(), DELTA);
        assertEquals(List.of(TripAddon.LUGGAGE), afterDisable.activeAddons());

        client.clearAddons();
        TripBreakdown cleared = client.getCurrentBreakdown().orElseThrow();
        assertEquals(3200.0, cleared.totalCost(), DELTA);
        assertTrue(cleared.activeAddons().isEmpty());
    }

    @Test
    void invalidTripParametersReportControlledErrorWithoutCorruptingState() {
        client.startTrip("B12", 3000.0);
        client.toggleAddon(TripAddon.NIGHT_SERVICE);

        client.startTrip("   ", 3000.0);
        client.startTrip("B12", -500.0);
        client.toggleAddon(null);

        assertEquals(3, output.errors.size());
        TripBreakdown preserved = client.getCurrentBreakdown().orElseThrow();
        assertEquals(4200.0, preserved.totalCost(), DELTA);
    }

    @Test
    void showTariffRatesAndDefaultConfigLoaderWorkProperly() {
        client.showTariffRates();
        assertEquals(1, output.configs.size());
        assertEquals(config, output.configs.getFirst());

        FareConfig loaded = FareConfigLoader.loadDefault();
        assertTrue(loaded.defaultBaseFare() >= 0.0);
        assertTrue(loaded.transferSurcharge() >= 0.0);
    }

    private static final class InMemoryTripOutput implements ITripOutput {

        private final List<FareConfig> configs = new ArrayList<>();
        private final List<TripBreakdown> breakdowns = new ArrayList<>();
        private final List<String> messages = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override
        public void showFareConfig(FareConfig config) {
            configs.add(config);
        }

        @Override
        public void showTripBreakdown(TripBreakdown breakdown) {
            breakdowns.add(breakdown);
        }

        @Override
        public void showMessage(String message) {
            messages.add(message);
        }

        @Override
        public void showError(String errorMessage) {
            errors.add(errorMessage);
        }
    }
}
