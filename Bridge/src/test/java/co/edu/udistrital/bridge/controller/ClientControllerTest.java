package co.edu.udistrital.bridge.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.udistrital.bridge.model.AudioChannel;
import co.edu.udistrital.bridge.model.BroadcastChannel;
import co.edu.udistrital.bridge.model.LedDisplayChannel;
import co.edu.udistrital.bridge.model.MobilePushChannel;
import co.edu.udistrital.bridge.view.IAlertOutput;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClientControllerTest {

    private RecordingAlertOutput outputDouble;
    private Client client;

    @BeforeEach
    void setUp() {
        outputDouble = new RecordingAlertOutput();
        List<BroadcastChannel> channels = List.of(
                new LedDisplayChannel(),
                new AudioChannel(),
                new MobilePushChannel()
        );
        client = new Client(outputDouble, channels);
    }

    @Test
    void dispatchesAllAlertTypesAndSwitchesChannelDynamically() {
        assertFalse(client.hasActiveAlert());
        assertEquals(3, client.getAvailableChannelNames().size());

        client.dispatchDelayAlert(0, "B10", "Tráfico denso", 12);
        assertTrue(client.hasActiveAlert());
        assertEquals("Pantalla LED de Estación", outputDouble.lastChannel);
        assertTrue(outputDouble.lastOutput.startsWith("[LED]"));

        client.switchChannelAndRedispatch(2);
        assertEquals("Notificación Push Móvil", outputDouble.lastChannel);
        assertTrue(outputDouble.lastOutput.startsWith("[PUSH]"));

        client.dispatchDetourAlert(1, "E32", "Desvío programado", "Calle 26");
        assertEquals("Aviso de Desvío", outputDouble.lastAlertType);
        assertEquals("Terminal de Audio", outputDouble.lastChannel);

        client.dispatchArrivalAlert(0, "G45", "Próximo servicio", 4, "Vagón 1");
        assertEquals("Próxima Llegada", outputDouble.lastAlertType);
        assertEquals("G45", outputDouble.lastRoute);
        assertTrue(outputDouble.errors.isEmpty());
    }

    @Test
    void reportsControlledErrorsWithoutCrashing() {
        client.switchChannelAndRedispatch(0);
        assertEquals(1, outputDouble.errors.size());

        client.dispatchDelayAlert(99, "B10", "Demora", 5);
        assertEquals(2, outputDouble.errors.size());

        client.dispatchDelayAlert(0, "", "Demora", 5);
        assertEquals(3, outputDouble.errors.size());
    }

    private static final class RecordingAlertOutput implements IAlertOutput {

        private String lastAlertType;
        private String lastChannel;
        private String lastRoute;
        private String lastOutput;
        private final List<String> errors = new ArrayList<>();

        @Override
        public void displayDispatchResult(
                String alertType,
                String channelName,
                String routeCode,
                String formattedOutput
        ) {
            this.lastAlertType = alertType;
            this.lastChannel = channelName;
            this.lastRoute = routeCode;
            this.lastOutput = formattedOutput;
        }

        @Override
        public void displayError(String errorMessage) {
            errors.add(errorMessage);
        }
    }
}
