package co.edu.udistrital.builder;

import co.edu.udistrital.builder.model.AbstractRouteBuilder;
import co.edu.udistrital.builder.model.DaytimeExpressBuilder;
import co.edu.udistrital.builder.model.DispatchRequest;
import co.edu.udistrital.builder.model.ExpressRoute;
import co.edu.udistrital.builder.model.NightTrunkBuilder;
import co.edu.udistrital.builder.model.RouteBuilder;
import co.edu.udistrital.builder.model.RouteDirector;
import co.edu.udistrital.builder.model.TransferPolicy;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RouteDirectorAndBuildersTest {

    private final RouteDirector director = new RouteDirector();

    @Test
    void directorExecutesStepsInStrictOrder() {
        List<String> callOrder = new ArrayList<>();
        RouteBuilder spyBuilder = new RouteBuilder() {
            private String origin;
            private final List<String> stops = new ArrayList<>();
            private String destination;
            private LocalTime departureTime;
            private int frequencyMinutes;
            private TransferPolicy policy;

            @Override
            public RouteBuilder reset() {
                callOrder.add("reset");
                stops.clear();
                return this;
            }

            @Override
            public RouteBuilder setOrigin(String origin) {
                callOrder.add("setOrigin");
                this.origin = origin;
                return this;
            }

            @Override
            public RouteBuilder addStop(String stop) {
                callOrder.add("addStop:" + stop);
                this.stops.add(stop);
                return this;
            }

            @Override
            public RouteBuilder setDestination(String destination) {
                callOrder.add("setDestination");
                this.destination = destination;
                return this;
            }

            @Override
            public RouteBuilder setSchedule(LocalTime departureTime, int frequencyMinutes) {
                callOrder.add("setSchedule");
                this.departureTime = departureTime;
                this.frequencyMinutes = frequencyMinutes;
                return this;
            }

            @Override
            public RouteBuilder setTransferPolicy(TransferPolicy transferPolicy) {
                callOrder.add("setTransferPolicy");
                this.policy = transferPolicy;
                return this;
            }

            @Override
            public ExpressRoute build() {
                callOrder.add("build");
                return new ExpressRoute("Espía", origin, stops, destination, departureTime, frequencyMinutes, policy);
            }

            @Override
            public String getProfileName() {
                return "Espía";
            }
        };

        DispatchRequest request = new DispatchRequest(
                "Portal Norte",
                List.of("Calle 100", "Héroes"),
                "Portal Sur",
                LocalTime.of(6, 30),
                10,
                TransferPolicy.MULTIPLE_TRANSFERS);

        director.constructRoute(spyBuilder, request);

        assertEquals(
                List.of(
                        "reset",
                        "setOrigin",
                        "addStop:Calle 100",
                        "addStop:Héroes",
                        "setDestination",
                        "setSchedule",
                        "setTransferPolicy",
                        "build"),
                callOrder);
    }

    @Test
    void sameDirectorProducesDistinctProductsWithDaytimeAndNightBuilders() {
        DispatchRequest request = new DispatchRequest(
                "Portal El Dorado",
                List.of("Avenida Rojas", "Salitre El Greco", "CAN"),
                "Universidades",
                LocalTime.of(22, 15),
                12,
                TransferPolicy.MULTIPLE_TRANSFERS);

        ExpressRoute daytimeRoute = director.constructRoute(new DaytimeExpressBuilder(), request);
        ExpressRoute nightRoute = director.constructRoute(new NightTrunkBuilder(), request);

        assertNotEquals(daytimeRoute, nightRoute);
        assertEquals(DaytimeExpressBuilder.PROFILE_NAME, daytimeRoute.getServiceProfile());
        assertEquals(3, daytimeRoute.getStops().size());
        assertFalse(daytimeRoute.isDirect());
        assertEquals(12, daytimeRoute.getFrequencyMinutes());
        assertEquals(TransferPolicy.MULTIPLE_TRANSFERS, daytimeRoute.getTransferPolicy());

        assertEquals(NightTrunkBuilder.PROFILE_NAME, nightRoute.getServiceProfile());
        assertTrue(nightRoute.isDirect());
        assertTrue(nightRoute.getStops().isEmpty());
        assertEquals(NightTrunkBuilder.MINIMUM_NIGHT_FREQUENCY_MINUTES, nightRoute.getFrequencyMinutes());
        assertEquals(TransferPolicy.DIRECT_NO_TRANSFER, nightRoute.getTransferPolicy());
    }

    @Test
    void rejectsMissingOriginEmptyDestinationOrNullDepartureTime() {
        DaytimeExpressBuilder builder = new DaytimeExpressBuilder();

        DispatchRequest missingOrigin = new DispatchRequest(
                "  ",
                List.of("Calle 45"),
                "Portal Américas",
                LocalTime.of(7, 0),
                15,
                TransferPolicy.TERMINAL_ONLY);
        assertThrows(IllegalArgumentException.class, () -> director.constructRoute(builder, missingOrigin));

        DispatchRequest emptyDestination = new DispatchRequest(
                "Portal 80",
                List.of("Granja"),
                "",
                LocalTime.of(7, 0),
                15,
                TransferPolicy.TERMINAL_ONLY);
        assertThrows(IllegalArgumentException.class, () -> director.constructRoute(builder, emptyDestination));

        DispatchRequest nullDepartureTime = new DispatchRequest(
                "Portal 80",
                List.of("Granja"),
                "Portal Tunal",
                null,
                15,
                TransferPolicy.TERMINAL_ONLY);
        assertThrows(IllegalArgumentException.class, () -> director.constructRoute(builder, nullDepartureTime));
    }

    @Test
    void builtRouteIsImmutableAndSupportsWeekendBuilderExtension() {
        RouteBuilder weekendBuilder = new AbstractRouteBuilder() {
            {
                reset();
            }

            @Override
            public RouteBuilder addStop(String stop) {
                if (stop != null && !stop.isBlank()) {
                    stops.add(stop.trim());
                }
                return this;
            }

            @Override
            protected TransferPolicy defaultTransferPolicy() {
                return TransferPolicy.TERMINAL_ONLY;
            }

            @Override
            public String getProfileName() {
                return "Expreso Fin de Semana";
            }
        };

        DispatchRequest weekendRequest = new DispatchRequest(
                "Portal Suba",
                List.of("Niza Calle 127", "Suba Calle 95"),
                "Museo del Oro",
                LocalTime.of(9, 0),
                20,
                TransferPolicy.TERMINAL_ONLY);

        ExpressRoute weekendRoute = director.constructRoute(weekendBuilder, weekendRequest);

        assertEquals("Expreso Fin de Semana", weekendRoute.getServiceProfile());
        assertEquals(List.of("Niza Calle 127", "Suba Calle 95"), weekendRoute.getStops());
        assertThrows(UnsupportedOperationException.class, () -> weekendRoute.getStops().add("Nueva"));
    }
}
