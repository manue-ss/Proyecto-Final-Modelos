package co.edu.udistrital.memento.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.memento.controller.Client;
import co.edu.udistrital.memento.controller.IShiftController;
import co.edu.udistrital.memento.model.ShiftHistory;
import co.edu.udistrital.memento.model.ShiftPlanner;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de {@link ConsoleShiftMenu} con entrada guionada y salida
 * en memoria.
 */
class ConsoleShiftMenuTest {

    @Test
    void menuShouldExecuteFullCheckpointFlowAndExitCleanly() {
        ScriptedIn in = new ScriptedIn(List.of(
                "1", "T-01", "Laura Díaz", "R-10", "BUS-10", "05:00", "13:00",
                "4", "Base mañana",
                "7",
                "6", "0",
                "0"));
        MemoryOut out = new MemoryOut();
        IShiftController controller = new Client(
                new ShiftPlanner(),
                new ShiftHistory(),
                new ConsoleShiftOutput(out));

        new ConsoleShiftMenu(controller, in, out).start();

        assertTrue(out.errors.isEmpty());
        assertTrue(out.lines.stream()
                .anyMatch(l -> l.contains("Programación restaurada")));
        assertTrue(out.lines.stream()
                .anyMatch(l -> l.contains("T-01")));
        assertTrue(out.lines.stream()
                .anyMatch(l -> l.contains("Cerrando el planificador")));
    }

    @Test
    void menuShouldReportInvalidOptionAndNonNumericInput() {
        ScriptedIn in = new ScriptedIn(List.of("abc", "99", "0"));
        MemoryOut out = new MemoryOut();
        IShiftController controller = new Client(
                new ShiftPlanner(),
                new ShiftHistory(),
                new ConsoleShiftOutput(out));

        new ConsoleShiftMenu(controller, in, out).start();

        assertEquals(2, out.errors.size());
        assertTrue(out.errors.get(1).contains("Opción no válida: 99"));
    }

    @Test
    void menuShouldTerminateGracefullyOnUnexpectedEof() {
        ScriptedIn in = new ScriptedIn(List.of("1", "T-01"));
        MemoryOut out = new MemoryOut();
        IShiftController controller = new Client(
                new ShiftPlanner(),
                new ShiftHistory(),
                new ConsoleShiftOutput(out));

        new ConsoleShiftMenu(controller, in, out).start();

        assertFalse(out.errors.isEmpty());
        assertTrue(out.errors.getLast().contains("Entrada finalizada"));
    }

    private static final class ScriptedIn implements IIn {

        private final Queue<String> inputs;

        private ScriptedIn(List<String> inputs) {
            this.inputs = new ArrayDeque<>(inputs);
        }

        @Override
        public String nextLine() {
            if (inputs.isEmpty()) {
                throw new NoSuchElementException("Fin de flujo de entrada.");
            }
            return inputs.remove();
        }

        @Override
        public int nextInt() {
            String token = nextLine().trim();
            try {
                return Integer.parseInt(token);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "El valor ingresado no es un número entero válido.");
            }
        }

        @Override
        public double nextDouble() {
            return Double.parseDouble(nextLine().trim());
        }

        @Override
        public void close() {
        }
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
