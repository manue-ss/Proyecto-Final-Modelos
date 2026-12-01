package co.edu.udistrital.singleton.controller;

import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.singleton.model.ClockConfig;
import co.edu.udistrital.singleton.model.IOperationalClock;
import co.edu.udistrital.singleton.model.OperationalClock;
import co.edu.udistrital.singleton.model.ShiftState;
import co.edu.udistrital.singleton.view.ConsoleClockView;
import co.edu.udistrital.singleton.view.IClockView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientTest {

    private IOperationalClock clock;
    private MemoryOut out;
    private Client client;

    @BeforeEach
    void setUp() {
        clock = OperationalClock.getInstance();
        clock.configure(new ClockConfig(
                LocalTime.of(5, 0),
                LocalTime.of(5, 0),
                LocalTime.of(23, 0),
                60_000L,
                1
        ));
        out = new MemoryOut();
        IClockView view = new ConsoleClockView(out);
        client = new Client(clock, view);
    }

    @Test
    void constructorRejectsNullDependencies() {
        IClockView view = new ConsoleClockView(new MemoryOut());
        assertThrows(NullPointerException.class, () -> new Client(null, view));
        assertThrows(NullPointerException.class, () -> new Client(clock, null));
    }

    @Test
    void clientOrchestratesAdvanceShiftAndEventHistoryThroughView() {
        LocalTime before = clock.getOfficialTime();

        client.showClockStatus("Patio de Buses");
        assertTrue(out.lines.stream().anyMatch(line -> line.contains("Panel 1 - Patio de Buses")));
        assertTrue(out.lines.stream().anyMatch(line -> line.contains("Panel 2 - Tablero de Salidas")));

        client.advanceMinutes("Patio de Buses", 20);
        assertEquals(before.plusMinutes(20), clock.getOfficialTime());
        assertTrue(out.lines.stream().anyMatch(line -> line.contains("+20 minutos")));

        client.registerEvent("Tablero de Salidas", "Salida Bus B12");
        client.showEventHistory();
        assertTrue(out.lines.stream().anyMatch(line -> line.contains("Salida Bus B12")));
    }

    @Test
    void clientRoutesValidationAndClosedShiftErrorsToView() {
        client.advanceMinutes("Patio de Buses", 0);
        assertFalse(out.errors.isEmpty());
        assertTrue(out.errors.getLast().contains("mayores que cero"));

        client.closeShift("Tablero de Salidas");
        assertEquals(ShiftState.CLOSED, clock.getShiftState());

        client.advanceMinutes("Patio de Buses", 5);
        assertTrue(out.errors.getLast().contains("cerrada"));

        client.openShift("Patio de Buses");
        assertEquals(ShiftState.OPEN, clock.getShiftState());
    }

    private static final class MemoryOut implements IOut {
        private final List<String> lines = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override
        public void show(String message) {
            lines.add(message);
        }

        @Override
        public void showLine(String message) {
            lines.add(message);
        }

        @Override
        public void showError(String errorMessage) {
            errors.add(errorMessage);
        }
    }
}
