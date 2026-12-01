package co.edu.udistrital.builder;

import co.edu.udistrital.builder.controller.Client;
import co.edu.udistrital.builder.model.DaytimeExpressBuilder;
import co.edu.udistrital.builder.model.DispatchRequest;
import co.edu.udistrital.builder.model.ExpressRoute;
import co.edu.udistrital.builder.model.NightTrunkBuilder;
import co.edu.udistrital.builder.model.RouteDirector;
import co.edu.udistrital.builder.model.TransferPolicy;
import co.edu.udistrital.io.view.IOut;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientControllerTest {

    private static final class RecordingOut implements IOut {
        private final List<String> errors = new ArrayList<>();

        @Override
        public void show(String message) {
        }

        @Override
        public void showLine(String message) {
        }

        @Override
        public void showError(String errorMessage) {
            errors.add(errorMessage);
        }
    }

    private RecordingOut out;
    private Client client;

    @BeforeEach
    void setUp() {
        out = new RecordingOut();
        client = new Client(
                new RouteDirector(),
                out,
                List.of(new DaytimeExpressBuilder(), new NightTrunkBuilder()));
    }

    @Test
    void buildsDaytimeAndNightRoutesAndStoresSessionHistory() {
        assertTrue(client.getBuiltRoutes().isEmpty());
        assertEquals(
                List.of(DaytimeExpressBuilder.PROFILE_NAME, NightTrunkBuilder.PROFILE_NAME),
                client.getAvailableProfiles());

        Optional<ExpressRoute> daytime = client.buildExpressRoute(
                DaytimeExpressBuilder.PROFILE_NAME,
                new DispatchRequest(
                        "Portal Usme",
                        List.of("Molinos", "Calle 40 Sur"),
                        "Calle 76",
                        LocalTime.of(5, 45),
                        8,
                        TransferPolicy.MULTIPLE_TRANSFERS));

        Optional<ExpressRoute> night = client.buildExpressRoute(
                NightTrunkBuilder.PROFILE_NAME,
                new DispatchRequest(
                        "Portal Américas",
                        List.of("Banderas"),
                        "Las Aguas",
                        LocalTime.of(23, 0),
                        15,
                        TransferPolicy.MULTIPLE_TRANSFERS));

        assertTrue(daytime.isPresent());
        assertTrue(night.isPresent());
        assertEquals(2, client.getBuiltRoutes().size());
        assertTrue(out.errors.isEmpty());
    }

    @Test
    void reportsValidationErrorsThroughOutputAbstractionWithoutStoringInvalidRoutes() {
        Optional<ExpressRoute> emptyDest = client.buildExpressRoute(
                DaytimeExpressBuilder.PROFILE_NAME,
                new DispatchRequest(
                        "Portal Sur",
                        List.of("Alquería"),
                        "",
                        LocalTime.of(6, 0),
                        10,
                        TransferPolicy.TERMINAL_ONLY));

        Optional<ExpressRoute> nullTime = client.buildExpressRoute(
                NightTrunkBuilder.PROFILE_NAME,
                new DispatchRequest(
                        "Portal Sur",
                        List.of(),
                        "Portal Norte",
                        null,
                        30,
                        TransferPolicy.DIRECT_NO_TRANSFER));

        Optional<ExpressRoute> unknownProfile = client.buildExpressRoute(
                "Perfil Inexistente",
                new DispatchRequest(
                        "Portal Sur",
                        List.of(),
                        "Portal Norte",
                        LocalTime.of(6, 0),
                        10,
                        TransferPolicy.DIRECT_NO_TRANSFER));

        assertTrue(emptyDest.isEmpty());
        assertTrue(nullTime.isEmpty());
        assertTrue(unknownProfile.isEmpty());
        assertEquals(3, out.errors.size());
        assertTrue(client.getBuiltRoutes().isEmpty());
    }
}
