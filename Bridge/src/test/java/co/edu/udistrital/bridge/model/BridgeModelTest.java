package co.edu.udistrital.bridge.model;

import co.edu.udistrital.bridge.model.alerts.AlertDispatchResult;
import co.edu.udistrital.bridge.model.alerts.DelayAlert;
import co.edu.udistrital.bridge.model.alerts.TravelerAlert;
import co.edu.udistrital.bridge.model.alerts.DetourAlert;
import co.edu.udistrital.bridge.model.alerts.ArrivalAlert;
import co.edu.udistrital.bridge.model.channels.IBroadcastChannel;
import co.edu.udistrital.bridge.model.channels.LedDisplay;
import co.edu.udistrital.bridge.model.channels.MobilePush;
import co.edu.udistrital.bridge.model.channels.Audio;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BridgeModelTest {

    @Test
    void fullAlertByChannelMatrixDispatchesEveryCombination() {
        List<IBroadcastChannel> channels = List.of(new LedDisplay(),
                new Audio(),
                new MobilePush()
        );

        for (IBroadcastChannel channel : channels) {
            DelayAlert delay = new DelayAlert(channel, "B12", "Congestión en troncal", 15);
            AlertDispatchResult delayResult = delay.send();
            assertEquals("Alerta de Demora", delayResult.alertType());
            assertEquals(channel.getChannelName(), delayResult.channelName());
            assertEquals("B12", delayResult.routeCode());
            assertTrue(delayResult.formattedOutput().toUpperCase().contains("B12"));
            assertTrue(delayResult.formattedOutput().contains("15"));

            DetourAlert detour = new DetourAlert(channel, "C40", "Cierre vial por obra", "Av. Caracas");
            AlertDispatchResult detourResult = detour.send();
            assertEquals("Aviso de Desvío", detourResult.alertType());
            assertEquals(channel.getChannelName(), detourResult.channelName());
            assertEquals("C40", detourResult.routeCode());
            assertTrue(detourResult.formattedOutput().toUpperCase().contains("AV. CARACAS"));

            ArrivalAlert arrival = new ArrivalAlert(channel, "T31", "Unidad articulada próxima", 3, "Vagón 2");
            AlertDispatchResult arrivalResult = arrival.send();
            assertEquals("Próxima Llegada", arrivalResult.alertType());
            assertEquals(channel.getChannelName(), arrivalResult.channelName());
            assertEquals("T31", arrivalResult.routeCode());
            assertTrue(arrivalResult.formattedOutput().toUpperCase().contains("VAGÓN 2"));
        }
    }

    @Test
    void dynamicChannelSwitchChangesOutputAtRuntime() {
        IBroadcastChannel initialChannel = new LedDisplay();
        IBroadcastChannel newChannel = new Audio();
        TravelerAlert alert = new DelayAlert(initialChannel, "K23", "Falla semafórica", 10);

        AlertDispatchResult firstResult = alert.send();
        assertEquals("LedDisplay", firstResult.channelName());
        assertTrue(firstResult.formattedOutput().startsWith("[LED]"));

        alert.setChannel(newChannel);
        AlertDispatchResult secondResult = alert.send();
        assertEquals("Audio", secondResult.channelName());
        assertTrue(secondResult.formattedOutput().startsWith("[AUDIO]"));
    }

    @Test
    void supportsNewChannelWithoutModifyingAlertsOcp() {
        IBroadcastChannel stubChannel = new IBroadcastChannel() {
            @Override
            public String getChannelName() {
                return "Panel Braille Stub";
            }

            @Override
            public String transmit(String alertType, String routeCode, String detailMessage) {
                return "[STUB-BRAILLE] " + routeCode + "::" + alertType + "::" + detailMessage;
            }
        };

        TravelerAlert alert = new ArrivalAlert(stubChannel, "H15", "Bus biarticulado", 2, "Andén A");
        AlertDispatchResult result = alert.send();

        assertEquals("Panel Braille Stub", result.channelName());
        assertTrue(result.formattedOutput().startsWith("[STUB-BRAILLE] H15::Próxima Llegada"));
    }

    @Test
    void rejectsNullChannelAndEmptyTexts() {
        IBroadcastChannel led = new LedDisplay();

        assertThrows(IllegalArgumentException.class,
                () -> new DelayAlert(null, "B12", "Demora", 5));
        assertThrows(IllegalArgumentException.class,
                () -> new DelayAlert(led, "   ", "Demora", 5));
        assertThrows(IllegalArgumentException.class,
                () -> new DelayAlert(led, "B12", "", 5));
        assertThrows(IllegalArgumentException.class,
                () -> new DelayAlert(led, "B12", "Demora", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new DetourAlert(led, "C10", "Desvío", "  "));
        assertThrows(IllegalArgumentException.class,
                () -> new ArrivalAlert(led, "T10", "Llegada", -1, "Andén 1"));
        assertThrows(IllegalArgumentException.class,
                () -> new ArrivalAlert(led, "T10", "Llegada", 4, ""));

        TravelerAlert validAlert = new DelayAlert(led, "B12", "Demora", 5);
        assertThrows(IllegalArgumentException.class, () -> validAlert.setChannel(null));
    }
}
