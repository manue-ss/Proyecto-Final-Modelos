package co.edu.udistrital.memento.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.memento.model.ShiftHistory;
import co.edu.udistrital.memento.model.ShiftPlanner;
import co.edu.udistrital.memento.view.ConsoleShiftOutput;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de caja negra del controlador {@link Client} con salida en memoria.
 */
class ClientControllerTest {

    private MemoryOut memoryOut;
    private IShiftController controller;

    @BeforeEach
    void setUp() {
        memoryOut = new MemoryOut();
        controller = new Client(
                new ShiftPlanner(),
                new ShiftHistory(),
                new ConsoleShiftOutput(memoryOut));
    }

    @Test
    void fullWorkflowShouldAddSaveModifyAndRestoreCheckpoint() {
        controller.addShift(
                "T-01", "María Rojas", "R-01", "BUS-01", "05:00", "13:00");
        controller.saveCheckpoint("Turno base");
        controller.addShift(
                "T-02", "Pedro Silva", "R-02", "BUS-02", "13:00", "21:00");
        controller.removeShift(0);

        memoryOut.clear();
        controller.restoreCheckpoint(0);

        assertTrue(memoryOut.errors.isEmpty());
        assertTrue(memoryOut.lines.stream()
                .anyMatch(line -> line.contains("Turno base")));
        assertTrue(memoryOut.lines.stream()
                .anyMatch(line -> line.contains("T-01")));
        assertTrue(memoryOut.lines.stream()
                .noneMatch(line -> line.contains("T-02")));
    }

    @Test
    void invalidInputsAndIndicesShouldReportControlledErrors() {
        controller.addShift(
                "T-01", "María Rojas", "R-01", "BUS-01", "hora-mala", "13:00");
        controller.saveCheckpoint("   ");
        controller.restoreCheckpoint(99);
        controller.removeShift(5);

        assertEquals(4, memoryOut.errors.size());
    }

    @Test
    void listingScheduleAndCheckpointsShouldEmitFormattedOutput() {
        controller.listCurrentSchedule();
        controller.listCheckpoints();

        assertTrue(memoryOut.lines.stream()
                .anyMatch(line -> line.contains("Sin turnos programados")));
        assertTrue(memoryOut.lines.stream()
                .anyMatch(line -> line.contains("No hay puntos de control")));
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

        void clear() {
            lines.clear();
            errors.clear();
        }
    }
}
