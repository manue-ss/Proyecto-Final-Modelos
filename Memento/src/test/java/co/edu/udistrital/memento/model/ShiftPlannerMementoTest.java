package co.edu.udistrital.memento.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias del patrón Memento sobre {@link ShiftPlanner},
 * {@link ShiftSnapshot} y {@link ShiftHistory}.
 */
class ShiftPlannerMementoTest {

    private ShiftPlanner planner;
    private ShiftHistory history;

    @BeforeEach
    void setUp() {
        planner = new ShiftPlanner();
        history = new ShiftHistory();
    }

    @Test
    void restoreShouldRecoverExactSavedShifts() {
        DriverShift shift1 = new DriverShift(
                "T-01",
                "Carlos Gómez",
                "R-10",
                "BUS-101",
                LocalTime.of(5, 0),
                LocalTime.of(13, 0));
        DriverShift shift2 = new DriverShift(
                "T-02",
                "Ana Torres",
                "R-20",
                "BUS-202",
                LocalTime.of(6, 0),
                LocalTime.of(14, 0));

        planner.addShift(shift1);
        planner.addShift(shift2);
        history.save(planner.createSnapshot("Borrador mañana"));

        planner.clearShifts();
        assertTrue(planner.getShifts().isEmpty());

        planner.restore(history.get(0));
        assertEquals(List.of(shift1, shift2), planner.getShifts());
    }

    @Test
    void subsequentChangesShouldNotAlterPreviousSnapshots() {
        DriverShift shift1 = DriverShift.of(
                "T-01", "Carlos Gómez", "R-10", "BUS-101", "05:00", "13:00");
        planner.addShift(shift1);
        ShiftSnapshot snapshot = planner.createSnapshot("Base inicial");
        history.save(snapshot);

        DriverShift shift2 = DriverShift.of(
                "T-02", "Luis Pérez", "R-15", "BUS-105", "14:00", "22:00");
        planner.addShift(shift2);
        planner.removeShift(0);

        assertEquals(1, snapshot.getShiftCount());
        assertEquals(List.of(shift2), planner.getShifts());

        planner.restore(history.get(0));
        assertEquals(List.of(shift1), planner.getShifts());
    }

    @Test
    void restoreShouldWorkInAnyOrderAcrossMultipleCheckpoints() {
        DriverShift s1 = DriverShift.of(
                "T-01", "Carlos Gómez", "R-10", "BUS-101", "05:00", "13:00");
        DriverShift s2 = DriverShift.of(
                "T-02", "Ana Torres", "R-20", "BUS-202", "06:00", "14:00");
        DriverShift s3 = DriverShift.of(
                "T-03", "Luis Pérez", "R-30", "BUS-303", "14:00", "22:00");

        planner.addShift(s1);
        history.save(planner.createSnapshot("Checkpoint 0"));

        planner.addShift(s2);
        history.save(planner.createSnapshot("Checkpoint 1"));

        planner.addShift(s3);
        history.save(planner.createSnapshot("Checkpoint 2"));

        planner.restore(history.get(0));
        assertEquals(List.of(s1), planner.getShifts());

        planner.restore(history.get(2));
        assertEquals(List.of(s1, s2, s3), planner.getShifts());

        planner.restore(history.get(1));
        assertEquals(List.of(s1, s2), planner.getShifts());
    }

    @Test
    void historyShouldThrowOnInvalidIndex() {
        assertTrue(history.isEmpty());
        assertThrows(IndexOutOfBoundsException.class, () -> history.get(0));

        planner.addShift(DriverShift.of(
                "T-01", "Carlos Gómez", "R-10", "BUS-101", "05:00", "13:00"));
        history.save(planner.createSnapshot("Único"));

        assertFalse(history.isEmpty());
        assertThrows(IndexOutOfBoundsException.class, () -> history.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> history.get(1));
    }

    @Test
    void plannerShouldRejectOverlapsAndExposeUnmodifiableList() {
        DriverShift morning = DriverShift.of(
                "T-01", "Carlos Gómez", "R-10", "BUS-101", "06:00", "14:00");
        DriverShift sameDriver = DriverShift.of(
                "T-02", "Carlos Gómez", "R-12", "BUS-104", "12:00", "18:00");
        DriverShift sameBus = DriverShift.of(
                "T-03", "Ana Torres", "R-12", "BUS-101", "10:00", "16:00");

        planner.addShift(morning);
        assertThrows(
                IllegalStateException.class,
                () -> planner.addShift(sameDriver));
        assertThrows(
                IllegalStateException.class,
                () -> planner.addShift(sameBus));
        assertThrows(
                UnsupportedOperationException.class,
                () -> planner.getShifts().clear());
    }

    @Test
    void plannerShouldRejectForeignSnapshotsAndInvalidInputs() {
        ShiftSnapshot foreign = new ShiftSnapshot() {
            @Override
            public String getLabel() {
                return "Externo";
            }

            @Override
            public LocalDateTime getCreatedAt() {
                return LocalDateTime.now();
            }

            @Override
            public int getShiftCount() {
                return 0;
            }
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> planner.restore(foreign));
        assertThrows(
                IllegalArgumentException.class,
                () -> DriverShift.of(
                        "T-01", "Carlos", "R-1", "BUS-1", "14:00", "10:00"));
        assertThrows(
                IllegalArgumentException.class,
                () -> DriverShift.of(
                        "T-01", "Carlos", "R-1", "BUS-1", "xx:yy", "10:00"));
        assertThrows(
                IllegalArgumentException.class,
                () -> planner.createSnapshot("   "));
        assertThrows(
                IllegalArgumentException.class, () -> planner.restore(null));
        assertThrows(
                IllegalArgumentException.class, () -> history.save(null));
        assertThrows(
                IndexOutOfBoundsException.class,
                () -> planner.removeShift(0));
    }
}
