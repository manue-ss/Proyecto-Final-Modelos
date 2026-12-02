package co.edu.udistrital.iterator.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.iterator.model.RouteItinerary;
import co.edu.udistrital.iterator.view.ItineraryView;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de caja negra del controlador {@link Client} con un doble de salida
 * en memoria.
 */
class ClientControllerTest {

    private InMemoryOut out;
    private Client client;

    @BeforeEach
    void setUp() {
        out = new InMemoryOut();
        ItineraryView view = new ItineraryView(out);
        client = new Client(new RouteItinerary("Corredor Caracas"), view);
    }

    @Test
    void registersStopsAndAdvancesBothTraversalsIndependently() {
        client.addStop("S-01", "Portal Usme", "Sur", true);
        client.addStop("S-02", "Molinos", "Sur", false);
        client.addStop("S-03", "Restrepo", "Centro-Sur", true);

        client.startAllStopsTraversal();
        client.startAccessibleStopsTraversal();

        client.nextAllStop();
        client.nextAllStop();
        client.nextAccessibleStop();

        String output = out.joinedLines();
        assertTrue(output.contains("Portal Usme"));
        assertTrue(output.contains("Molinos"));
        assertTrue(output.contains(
                "[Asistencia - Solo accesibles PMR] Siguiente parada -> "
                + "[S-01] Portal Usme"));

        out.clear();
        client.nextAccessibleStop();
        assertTrue(out.joinedLines().contains("[S-03] Restrepo"));

        out.clear();
        client.nextAccessibleStop();
        assertTrue(out.joinedLines().contains(
                "ha finalizado; no hay más paradas."));
    }

    @Test
    void reportsControlledErrorsWithoutThrowingExceptions() {
        client.nextAllStop();
        assertEquals(1, out.errors.size());
        assertTrue(out.errors.get(0).contains(
                "Primero debe iniciar el recorrido"));

        out.clear();
        client.addStop("", "Inválida", "Centro", true);
        assertEquals(1, out.errors.size());
        assertTrue(out.errors.get(0).contains("código de la parada"));
    }

    @Test
    void showsItineraryAndCursorStatus() {
        client.addStop("S-01", "Héroes", "Norte", true);
        client.startAllStopsTraversal();
        out.clear();

        client.showItineraryStatus();

        String output = out.joinedLines();
        assertTrue(output.contains("Corredor: Corredor Caracas"));
        assertTrue(output.contains("Paradas registradas: 1"));
        assertTrue(output.contains(
                "Cursor Pasajeros (Todas): Activo (con paradas pendientes)"));
        assertTrue(output.contains(
                "Cursor Asistencia (PMR): No iniciado"));
    }

    @Test
    void validatesNullCollaboratorsAndEmptyTraversalStart() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ItineraryView(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(null, new ItineraryView(out)));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(new RouteItinerary("Corredor"), null));

        client.startAllStopsTraversal();
        client.startAccessibleStopsTraversal();
        assertTrue(out.joinedLines().contains(
                "no hay paradas disponibles para este modo."));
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

        void clear() {
            lines.clear();
            errors.clear();
        }

        String joinedLines() {
            return String.join("\n", lines);
        }
    }
}
