package co.edu.udistrital.decorator.view;

import co.edu.udistrital.decorator.controller.Client;
import co.edu.udistrital.decorator.model.FareConfig;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Prueba de integración del menú de consola {@link TripConsoleMenu} usando
 * dobles guionados de {@link IIn} y {@link IOut}.
 */
class TripConsoleMenuTest {

    @Test
    void menuProcessesTripCreationTogglesAndExitCleanly() {
        FareConfig config = new FareConfig(3200.0, 800.0, 1500.0, 1200.0);
        InMemoryOut out = new InMemoryOut();
        TripConsoleView view = new TripConsoleView(out);
        Client client = new Client(config, view);

        ScriptedIn in = new ScriptedIn(List.of(
                1,          // Iniciar viaje con tarifa por defecto
                "K86",      // Ruta
                3,          // Activar transbordo (+800 -> 4000)
                5,          // Activar nocturno (+1200 -> 5200)
                0           // Salir
        ));

        TripConsoleMenu menu = new TripConsoleMenu(client, in, out);
        menu.start();

        assertTrue(client.getCurrentBreakdown().isPresent());
        assertEquals(5200.0, client.getCurrentBreakdown().get().totalCost(), 0.001);
        assertTrue(out.lines.stream().anyMatch(line -> line.contains("K86")));
        assertTrue(out.errors.isEmpty());
    }

    private static final class ScriptedIn implements IIn {

        private final Queue<Object> inputs;

        private ScriptedIn(List<Object> inputs) {
            this.inputs = new ArrayDeque<>(inputs);
        }

        @Override
        public String nextLine() {
            return String.valueOf(inputs.remove());
        }

        @Override
        public int nextInt() {
            return (Integer) inputs.remove();
        }

        @Override
        public double nextDouble() {
            return ((Number) inputs.remove()).doubleValue();
        }

        @Override
        public void close() {
        }
    }

    private static final class InMemoryOut implements IOut {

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
