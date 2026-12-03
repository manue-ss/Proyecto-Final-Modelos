package co.edu.udistrital.iterator.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.iterator.controller.Client;
import co.edu.udistrital.iterator.model.RouteItinerary;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de {@link ConsoleMenu} sobre el menú dinámico respaldado
 * por mapa, registro y lambdas.
 */
class ConsoleMenuTest {

    @Test
    void constructorRejectsNullDependencies() {
        InMemoryOut out = new InMemoryOut();
        InMemoryIn in = new InMemoryIn();
        Client client = new Client(
                new RouteItinerary("Corredor Sur"), new ItineraryView(out));

        assertThrows(IllegalArgumentException.class,
                () -> new ConsoleMenu(null, in, out));
        assertThrows(IllegalArgumentException.class,
                () -> new ConsoleMenu(client, null, out));
        assertThrows(IllegalArgumentException.class,
                () -> new ConsoleMenu(client, in, null));
    }

    @Test
    void startRendersOptionsInDeterministicOrderAndClosesInputOnExit() {
        InMemoryOut out = new InMemoryOut();
        InMemoryIn in = new InMemoryIn();
        in.enqueue("0");

        Client client = new Client(
                new RouteItinerary("Corredor Sur"), new ItineraryView(out));
        ConsoleMenu menu = new ConsoleMenu(client, in, out);

        menu.start();

        assertTrue(in.closed);
        List<String> lines = out.lines;
        int firstOption = indexOfPrefix(lines, "1. ");
        int secondOption = indexOfPrefix(lines, "2. ");
        int thirdOption = indexOfPrefix(lines, "3. ");
        int fourthOption = indexOfPrefix(lines, "4. ");
        int fifthOption = indexOfPrefix(lines, "5. ");
        int sixthOption = indexOfPrefix(lines, "6. ");
        int exitOption = indexOfPrefix(lines, "0. Salir");

        assertTrue(firstOption >= 0);
        assertTrue(firstOption < secondOption);
        assertTrue(secondOption < thirdOption);
        assertTrue(thirdOption < fourthOption);
        assertTrue(fourthOption < fifthOption);
        assertTrue(fifthOption < sixthOption);
        assertTrue(sixthOption < exitOption);
        assertTrue(lines.contains("Saliendo del sistema de itinerarios."));
    }

    @Test
    void dispatchesAllWorkflowOptionsAndRecoversFromInvalidInputs() {
        InMemoryOut out = new InMemoryOut();
        InMemoryIn in = new InMemoryIn();

        in.enqueue("abc");
        in.enqueue("99");
        in.enqueue("1");
        in.enqueue("P-01");
        in.enqueue("Portal Sur");
        in.enqueue("Sur");
        in.enqueue("quizas");
        in.enqueue("1");
        in.enqueue("P-01");
        in.enqueue("Portal Sur");
        in.enqueue("Sur");
        in.enqueue("s");
        in.enqueue("1");
        in.enqueue("P-02");
        in.enqueue("Venecia");
        in.enqueue("Sur");
        in.enqueue("n");
        in.enqueue("2");
        in.enqueue("4");
        in.enqueue("3");
        in.enqueue("5");
        in.enqueue("6");
        in.enqueue("0");

        Client client = new Client(
                new RouteItinerary("Corredor Sur"), new ItineraryView(out));
        ConsoleMenu menu = new ConsoleMenu(client, in, out);

        menu.start();

        String output = String.join("\n", out.lines);
        assertTrue(output.contains("[P-01] Portal Sur"));
        assertTrue(output.contains("[P-02] Venecia"));
        assertTrue(output.contains("Cursor Pasajeros (Todas): Activo"));
        assertTrue(output.contains("Cursor Asistencia (PMR): Finalizado"));
        assertEquals(3, out.errors.size());
        assertTrue(out.errors.get(0).contains("número entero válido"));
        assertTrue(out.errors.get(1).contains("Opción no válida"));
        assertTrue(out.errors.get(2).contains("Respuesta inválida"));
        assertTrue(in.closed);
    }

    @Test
    void exitsGracefullyAndClosesInputOnEof() {
        InMemoryOut out = new InMemoryOut();
        InMemoryIn in = new InMemoryIn();

        Client client = new Client(
                new RouteItinerary("Corredor Sur"), new ItineraryView(out));
        ConsoleMenu menu = new ConsoleMenu(client, in, out);

        menu.start();

        assertTrue(in.closed);
        assertTrue(out.lines.contains(
                "Entrada finalizada. Saliendo del sistema de itinerarios."));
    }

    @Test
    void recoversWhenInputReturnsNullForYesNo() {
        InMemoryOut out = new InMemoryOut();
        InMemoryIn in = new InMemoryIn();
        in.enqueue("1");
        in.enqueue("P-01");
        in.enqueue("Portal Sur");
        in.enqueue("Sur");
        in.enqueueNull();
        in.enqueue("0");

        Client client = new Client(
                new RouteItinerary("Corredor Sur"), new ItineraryView(out));
        ConsoleMenu menu = new ConsoleMenu(client, in, out);

        menu.start();

        assertTrue(in.closed);
        assertEquals(1, out.errors.size());
        assertTrue(out.errors.get(0).contains("Respuesta inválida"));
    }

    private int indexOfPrefix(List<String> lines, String prefix) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).startsWith(prefix)) {
                return i;
            }
        }
        return -1;
    }

    private static final class InMemoryIn implements IIn {

        private final List<String> inputs = new ArrayList<>();
        private int cursor;
        private boolean closed;

        void enqueue(String token) {
            inputs.add(token);
        }

        void enqueueNull() {
            inputs.add(null);
        }

        @Override
        public String nextLine() {
            if (cursor >= inputs.size()) {
                throw new NoSuchElementException("Sin más líneas.");
            }
            return inputs.get(cursor++);
        }

        @Override
        public int nextInt() {
            String token = nextLine();
            if (token == null) {
                throw new IllegalArgumentException(
                        "El valor ingresado no es un número entero válido.");
            }
            try {
                return Integer.parseInt(token.strip());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "El valor ingresado no es un número entero válido.");
            }
        }

        @Override
        public double nextDouble() {
            throw new UnsupportedOperationException("No utilizado.");
        }

        @Override
        public void close() {
            closed = true;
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
