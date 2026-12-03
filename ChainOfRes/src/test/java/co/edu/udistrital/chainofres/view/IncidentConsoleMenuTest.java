package co.edu.udistrital.chainofres.view;

import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.udistrital.chainofres.controller.Client;
import co.edu.udistrital.chainofres.model.ControlCenterHandler;
import co.edu.udistrital.chainofres.model.IncidentHandler;
import co.edu.udistrital.chainofres.model.LineSupervisorHandler;
import co.edu.udistrital.chainofres.model.StationOperatorHandler;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de {@link IncidentConsoleMenu} con E/S guionada.
 */
class IncidentConsoleMenuTest {

    /**
     * Verifica despacho de opciones del mapa, errores y cierre limpio.
     */
    @Test
    void dispatchesMapOptionsHandlesInvalidInputsAndExits() {
        IncidentHandler chain = new StationOperatorHandler();
        chain.setNext(new LineSupervisorHandler())
                .setNext(new ControlCenterHandler());
        RecordingOut out = new RecordingOut();
        Client client = new Client(chain, new IncidentConsolePresenter(out));
        ScriptedIn in = new ScriptedIn(List.of(
                "abc",
                "9",
                "1",
                "INC-20",
                "Portal Norte",
                "Torniquete bloqueado",
                "1",
                "2",
                "3"));

        IncidentConsoleMenu menu = new IncidentConsoleMenu(client, in, out);
        menu.start();

        assertTrue(out.lines.stream()
                .anyMatch(l -> l.contains("1. Reportar incidencia operativa")));
        assertTrue(out.lines.stream()
                .anyMatch(l -> l.contains("2. Consultar historial")));
        assertTrue(out.lines.stream()
                .anyMatch(l -> l.contains("3. Salir")));
        assertTrue(out.errors.stream()
                .anyMatch(e -> e.contains("Opciones disponibles: 1, 2, 3")));
        assertTrue(out.lines.stream()
                .anyMatch(l -> l.contains("Operador de Estación")));
        assertTrue(in.closed);
    }

    /**
     * Entrada guionada en memoria para simular respuestas del usuario.
     */
    private static final class ScriptedIn implements IIn {

        private final Queue<String> inputs;
        private boolean closed;

        /**
         * Crea una entrada guionada con la secuencia de líneas esperada.
         *
         * @param inputs lista ordenada de entradas simuladas
         */
        private ScriptedIn(List<String> inputs) {
            this.inputs = new ArrayDeque<>(inputs);
        }

        @Override
        public String nextLine() {
            return inputs.remove();
        }

        @Override
        public int nextInt() {
            try {
                return Integer.parseInt(inputs.remove().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Entero inválido.");
            }
        }

        @Override
        public double nextDouble() {
            return Double.parseDouble(inputs.remove().trim());
        }

        @Override
        public void close() {
            this.closed = true;
        }
    }

    /**
     * Salida en memoria que registra mensajes y errores emitidos.
     */
    private static final class RecordingOut implements IOut {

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
