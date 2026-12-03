package co.edu.udistrital.visitor;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.visitor.controller.Client;
import co.edu.udistrital.visitor.model.ServiceCenterFleet;
import co.edu.udistrital.visitor.model.WheelRegistry;
import co.edu.udistrital.visitor.view.VisitorConsoleMenu;
import co.edu.udistrital.visitor.view.VisitorConsoleView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.NoSuchElementException;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias sobre el menú de consola {@link VisitorConsoleMenu} con
 * entrada guionizada en memoria.
 */
public class VisitorConsoleMenuTest {

    private InMemoryOut outSpy;
    private Client client;

    @BeforeEach
    public void setUp() {
        WheelRegistry catalog = TestFixtures.defaultCatalog();
        ServiceCenterFleet fleet = TestFixtures.defaultFleet(catalog);
        outSpy = new InMemoryOut();
        client = new Client(
                fleet,
                catalog,
                TestFixtures.defaultGasStation(),
                TestFixtures.defaultWorkshop(),
                new VisitorConsoleView(outSpy)
        );
    }

    @Test
    public void menuDispatchesRegistrationServiceAndCleanExit() {
        ScriptedIn inSpy = new ScriptedIn()
                .ints(1, 1, 1, 1, 2, 6, 0)
                .doubles(60.0, 20.0)
                .lines("BUS900", "S", "BUS900");

        VisitorConsoleMenu menu = new VisitorConsoleMenu(client, inSpy, outSpy);
        menu.start();

        String output = outSpy.joinedLines();
        assertTrue(outSpy.getErrors().isEmpty());
        assertTrue(output.contains("BUS900"));
        assertTrue(output.contains("Estación de Servicio"));
        assertTrue(output.contains("Finalizando programa..."));
        assertTrue(inSpy.isClosed());
    }

    @Test
    public void menuReportsOutOfRangeOptionAndContinuesLoop() {
        ScriptedIn inSpy = new ScriptedIn().ints(99, 0);

        VisitorConsoleMenu menu = new VisitorConsoleMenu(client, inSpy, outSpy);
        menu.start();

        assertEquals(1, outSpy.getErrors().size());
        String error = outSpy.getErrors().get(0);
        assertTrue(error.contains("Opción fuera de rango."));
        assertTrue(outSpy.joinedLines().contains("Finalizando programa..."));
        assertTrue(inSpy.isClosed());
    }

    @Test
    public void menuReportsOutOfRangeVehicleTypeAndContinuesLoop() {
        ScriptedIn inSpy = new ScriptedIn().ints(1, 9, 0);

        VisitorConsoleMenu menu = new VisitorConsoleMenu(client, inSpy, outSpy);
        menu.start();

        assertEquals(1, outSpy.getErrors().size());
        String error = outSpy.getErrors().get(0);
        assertTrue(error.contains("Tipo de vehículo fuera de rango."));
        assertTrue(outSpy.joinedLines().contains("Finalizando programa..."));
        assertTrue(inSpy.isClosed());
    }

    @Test
    public void menuRejectsInvalidYesNoAndExitsCleanlyOnEof() {
        ScriptedIn inSpy = new ScriptedIn()
                .ints(1, 1, 1)
                .doubles(60.0, 20.0)
                .lines("BUS901", "QUIZAS");

        VisitorConsoleMenu menu = new VisitorConsoleMenu(client, inSpy, outSpy);
        menu.start();

        assertEquals(1, outSpy.getErrors().size());
        assertTrue(outSpy.getErrors().get(0).contains("Respuesta inválida."));
        String output = outSpy.joinedLines();
        assertTrue(output.contains("Entrada finalizada. Cerrando menú..."));
        assertTrue(inSpy.isClosed());
    }

    private static final class ScriptedIn implements IIn {

        private final Queue<Integer> ints = new ArrayDeque<>();
        private final Queue<Double> doubles = new ArrayDeque<>();
        private final Queue<String> lines = new ArrayDeque<>();
        private boolean closed;

        ScriptedIn ints(int... values) {
            for (int value : values) {
                ints.add(value);
            }
            return this;
        }

        ScriptedIn doubles(double... values) {
            for (double value : values) {
                doubles.add(value);
            }
            return this;
        }

        ScriptedIn lines(String... values) {
            for (String value : values) {
                lines.add(value);
            }
            return this;
        }

        @Override
        public String nextLine() {
            if (lines.isEmpty()) {
                throw new NoSuchElementException(
                        "Cola de cadenas vacía en ScriptedIn.");
            }
            return lines.remove();
        }

        @Override
        public int nextInt() {
            if (ints.isEmpty()) {
                throw new NoSuchElementException(
                        "Cola de enteros vacía en ScriptedIn.");
            }
            return ints.remove();
        }

        @Override
        public double nextDouble() {
            if (doubles.isEmpty()) {
                throw new NoSuchElementException(
                        "Cola de decimales vacía en ScriptedIn.");
            }
            return doubles.remove();
        }

        @Override
        public void close() {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }
}
