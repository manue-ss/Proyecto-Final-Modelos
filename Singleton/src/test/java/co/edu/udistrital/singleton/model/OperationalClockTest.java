package co.edu.udistrital.singleton.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OperationalClockTest {

    private OperationalClock clock;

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
    }

    @AfterEach
    void tearDown() {
        clock.stopAutoAdvance();
    }

    @Test
    void getInstanceReturnsSameInstanceAcrossMultipleCalls() {
        OperationalClock first = OperationalClock.getInstance();
        OperationalClock second = OperationalClock.getInstance();
        OperationalClock third = OperationalClock.getInstance();

        assertSame(first, second);
        assertSame(second, third);
    }

    @Test
    void changesFromOneConsumerAreImmediatelyVisibleToAnotherConsumer() {
        DispatchConsumer busYard = new DispatchConsumer("Patio de Buses");
        DispatchConsumer departureBoard = new DispatchConsumer("Tablero de Salidas");

        assertEquals(LocalTime.of(5, 0), busYard.consultOfficialTime());
        assertEquals(LocalTime.of(5, 0), departureBoard.consultOfficialTime());
        assertTrue(departureBoard.isShiftOpen());

        busYard.advanceMinutes(25);
        assertEquals(LocalTime.of(5, 25), departureBoard.consultOfficialTime());

        departureBoard.closeShift();
        assertFalse(busYard.isShiftOpen());

        busYard.openShift();
        assertTrue(departureBoard.isShiftOpen());
    }

    @Test
    void advanceMinutesThrowsWhenShiftIsClosed() {
        DispatchConsumer busYard = new DispatchConsumer("Patio de Buses");
        DispatchConsumer departureBoard = new DispatchConsumer("Tablero de Salidas");

        departureBoard.closeShift();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> busYard.advanceMinutes(10)
        );
        assertTrue(exception.getMessage().contains("cerrada"));
        assertEquals(LocalTime.of(5, 0), departureBoard.consultOfficialTime());
    }

    @Test
    void advanceMinutesThrowsWhenMinutesAreZeroOrNegative() {
        DispatchConsumer busYard = new DispatchConsumer("Patio de Buses");

        assertThrows(IllegalArgumentException.class, () -> busYard.advanceMinutes(0));
        assertThrows(IllegalArgumentException.class, () -> busYard.advanceMinutes(-15));
        assertEquals(LocalTime.of(5, 0), busYard.consultOfficialTime());
    }

    @Test
    void recordEventStoresTimestampAndBlocksWhenShiftIsClosed() {
        DispatchConsumer incidents = new DispatchConsumer("Registro de Incidencias");
        incidents.advanceMinutes(15);
        incidents.logEvent("Despacho Ruta K10 sin novedad");

        assertEquals(2, clock.getEvents().size());
        DispatchEvent lastEvent = clock.getEvents().get(1);
        assertEquals(LocalTime.of(5, 15), lastEvent.timestamp());
        assertEquals("Registro de Incidencias", lastEvent.subsystem());
        assertEquals("Despacho Ruta K10 sin novedad", lastEvent.description());

        incidents.closeShift();
        assertThrows(IllegalStateException.class, () -> incidents.logEvent("Intento fuera de jornada"));
    }

    @Test
    void invalidShiftTransitionsAndBlankInputsThrowControlledExceptions() {
        assertThrows(IllegalStateException.class, () -> clock.openShift("Patio de Buses"));

        clock.closeShift("Patio de Buses");
        assertThrows(IllegalStateException.class, () -> clock.closeShift("Tablero de Salidas"));

        assertThrows(IllegalArgumentException.class, () -> clock.openShift(" "));
        assertThrows(IllegalArgumentException.class, () -> new DispatchConsumer(""));
    }

    @Test
    void automaticTickClosesAndOpensShiftAtConfiguredHours() {
        clock.configure(new ClockConfig(
                LocalTime.of(22, 59),
                LocalTime.of(5, 0),
                LocalTime.of(23, 0),
                60_000L,
                1
        ));
        assertTrue(clock.isShiftOpen());

        clock.advanceAutomaticTick();
        assertEquals(LocalTime.of(23, 0), clock.getOfficialTime());
        assertFalse(clock.isShiftOpen());
        assertTrue(clock.getEvents().getLast().description().contains("Cierre automático"));

        clock.configure(new ClockConfig(
                LocalTime.of(4, 59),
                LocalTime.of(5, 0),
                LocalTime.of(23, 0),
                60_000L,
                1
        ));
        assertFalse(clock.isShiftOpen());

        clock.advanceAutomaticTick();
        assertEquals(LocalTime.of(5, 0), clock.getOfficialTime());
        assertTrue(clock.isShiftOpen());
        assertTrue(clock.getEvents().getLast().description().contains("Apertura automática"));
    }

    @Test
    void backgroundThreadAdvancesClockAndStopsDeterministically() throws InterruptedException {
        clock.configure(new ClockConfig(
                LocalTime.of(4, 58),
                LocalTime.of(5, 0),
                LocalTime.of(23, 0),
                15L,
                1
        ));

        clock.startAutoAdvance();
        assertTrue(clock.isAutoAdvanceRunning());

        long deadline = System.currentTimeMillis() + 1_500L;
        while (!clock.isShiftOpen() && System.currentTimeMillis() < deadline) {
            Thread.sleep(15L);
        }

        clock.stopAutoAdvance();
        assertFalse(clock.isAutoAdvanceRunning());
        assertTrue(clock.isShiftOpen());
        assertFalse(clock.getOfficialTime().isBefore(LocalTime.of(5, 0)));
    }
}
