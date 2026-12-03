package co.edu.udistrital.interpreter;

import co.edu.udistrital.interpreter.controller.Client;
import co.edu.udistrital.interpreter.model.BooleanRuleParser;
import co.edu.udistrital.interpreter.model.IRuleParser;
import co.edu.udistrital.interpreter.model.IStationValidator;
import co.edu.udistrital.interpreter.model.StationValidator;
import co.edu.udistrital.interpreter.view.ConsoleInterpreterView;
import co.edu.udistrital.interpreter.view.ConsoleMenu;
import co.edu.udistrital.interpreter.view.IInterpreterView;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de caja negra para el controlador Client y el flujo del menú de
 * consola utilizando dobles de entrada y salida en memoria.
 */
public class ClientControllerTest {

    private static final String SEPARATOR =
            "-------------------------------------------------------";

    private IStationValidator validator;
    private MemoryOut memoryOut;
    private IInterpreterView view;
    private Client client;

    @BeforeEach
    public void setUp() {
        IRuleParser parser = new BooleanRuleParser();
        validator = new StationValidator(
                "VAL-EST-01",
                "Política Base Zona Norte / No Festivo",
                "(ZONA_NORTE AND HORA_VALLE) OR NOT DIA_FESTIVO",
                parser
        );
        memoryOut = new MemoryOut();
        view = new ConsoleInterpreterView(memoryOut);
        client = new Client(validator, view);
    }

    @Test
    public void testClientUseCasesAndErrorHandlingWithMemoryOutput() {
        client.showActivePolicy();
        assertTrue(
                memoryOut.containsLine(
                        "((ZONA_NORTE AND HORA_VALLE) OR (NOT DIA_FESTIVO))"
                )
        );

        memoryOut.clear();
        client.updatePolicy(
                "Política Norte Hábiles",
                "ZONA_NORTE AND NOT DIA_FESTIVO"
        );
        assertTrue(memoryOut.containsLine("[POLÍTICA ACTUALIZADA]"));
        assertTrue(
                memoryOut.containsLine("(ZONA_NORTE AND (NOT DIA_FESTIVO))")
        );

        client.updatePolicy("Inválida", "OR ZONA_NORTE");
        assertEquals(1, memoryOut.errors.size());

        memoryOut.clear();
        client.listRegisteredTrips();
        client.validateAllRegisteredTrips();
        assertEquals(
                2,
                countOccurrences(
                        memoryOut.lines,
                        "No hay viajes registrados en el sistema."
                )
        );

        memoryOut.clear();
        client.registerTrip(
                "TULLAVE-801",
                "Portal Norte",
                "ZONA_NORTE",
                "HORA_PICO",
                "DIA_HABIL"
        );
        client.registerTrip(
                "TULLAVE-802",
                "Portal Norte",
                "ZONA_NORTE",
                "HORA_PICO",
                "DIA_FESTIVO"
        );
        client.registerTrip(
                "TULLAVE-801",
                "Otra",
                "ZONA_SUR",
                "HORA_PICO",
                "DIA_HABIL"
        );
        client.registerTrip(
                "TULLAVE-803",
                "Otra",
                "ZONA$INVALIDA",
                "HORA_PICO",
                "DIA_HABIL"
        );
        assertEquals(2, memoryOut.errors.size());

        memoryOut.clear();
        client.listRegisteredTrips();
        assertTrue(memoryOut.containsLine("[VIAJES REGISTRADOS: 2]"));
        assertTrue(memoryOut.containsLine("TULLAVE-801"));
        assertTrue(memoryOut.containsLine("TULLAVE-802"));
        assertEquals(2, countOccurrences(memoryOut.lines, SEPARATOR));

        memoryOut.clear();
        client.validateRegisteredTrip("TULLAVE-801");
        assertTrue(
                memoryOut.containsLine(
                        "ACCESO AUTORIZADO (Torniquete Liberado)"
                )
        );
        assertEquals(0, memoryOut.errors.size());

        memoryOut.clear();
        client.validateRegisteredTrip("TULLAVE-802");
        assertTrue(
                memoryOut.containsLine(
                        "ACCESO DENEGADO (Torniquete Bloqueado)"
                )
        );
        assertEquals(0, memoryOut.errors.size());

        memoryOut.clear();
        client.validateRegisteredTrip("NO-EXISTE");
        assertEquals(1, memoryOut.errors.size());

        memoryOut.clear();
        client.validateAllRegisteredTrips();
        assertTrue(memoryOut.containsLine("TULLAVE-801"));
        assertTrue(memoryOut.containsLine("TULLAVE-802"));
    }

    @Test
    public void testClientAdHocAndCustomRuleLeaveStateUntouched() {
        client.validateAdHocTrip(
                "TULLAVE-901",
                "Museo Nacional",
                "ZONA_CENTRO",
                "HORA_VALLE",
                "DIA_HABIL"
        );
        assertTrue(
                memoryOut.containsLine(
                        "ACCESO AUTORIZADO (Torniquete Liberado)"
                )
        );

        memoryOut.clear();
        client.validateAdHocTrip(
                "TULLAVE-902",
                "Restrepo",
                "ZONA_SUR",
                "HORA_PICO",
                "DIA_FESTIVO"
        );
        assertTrue(
                memoryOut.containsLine(
                        "ACCESO DENEGADO (Torniquete Bloqueado)"
                )
        );

        client.validateAdHocTrip(
                "",
                "Restrepo",
                "ZONA_SUR",
                "HORA_PICO",
                "DIA_FESTIVO"
        );
        assertTrue(validator.getRegisteredTrips().isEmpty());
        assertEquals(1, memoryOut.errors.size());

        memoryOut.clear();
        client.interpretCustomRule(
                "HORA_NOCTURNA OR DIA_FESTIVO",
                "TULLAVE-903",
                "Banderas",
                "ZONA_OCCIDENTE",
                "HORA_PICO",
                "DIA_FESTIVO"
        );
        assertTrue(memoryOut.containsLine("(HORA_NOCTURNA OR DIA_FESTIVO)"));
        assertTrue(
                memoryOut.containsLine(
                        "ACCESO AUTORIZADO (Torniquete Liberado)"
                )
        );

        client.interpretCustomRule(
                "(HORA_NOCTURNA",
                "TULLAVE-903",
                "Banderas",
                "ZONA_OCCIDENTE",
                "HORA_PICO",
                "DIA_FESTIVO"
        );
        assertEquals(1, memoryOut.errors.size());
        assertEquals(
                "((ZONA_NORTE AND HORA_VALLE) OR (NOT DIA_FESTIVO))",
                validator.getActivePolicy().canonicalGrammar()
        );
    }

    @Test
    public void testConsoleMenuDispatchesOptionsAndClosesInputOnExit() {
        ScriptedIn scriptedIn = new ScriptedIn("1", "99", "0");
        ConsoleMenu menu = new ConsoleMenu(client, scriptedIn, memoryOut);

        menu.start();

        assertTrue(scriptedIn.closed);
        assertTrue(
                memoryOut.containsLine(
                        "1. Consultar política tarifaria activa"
                )
        );
        assertTrue(memoryOut.containsLine("0. Salir"));
        assertTrue(memoryOut.containsLine("[POLÍTICA TARIFARIA ACTIVA]"));
        assertTrue(memoryOut.containsLine("Finalizando programa..."));
        assertEquals(1, memoryOut.errors.size());
        assertEquals("Opción inválida: 99.", memoryOut.errors.get(0));
    }

    @Test
    public void testNullDependenciesThrowException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ConsoleInterpreterView(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(null, view)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(validator, null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new ConsoleMenu(null, new ScriptedIn("0"), memoryOut)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new ConsoleMenu(client, null, memoryOut)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new ConsoleMenu(client, new ScriptedIn("0"), null)
        );
    }

    private int countOccurrences(List<String> lines, String target) {
        int count = 0;
        for (String line : lines) {
            if (line.equals(target) || line.contains(target)) {
                count++;
            }
        }
        return count;
    }

    private static final class MemoryOut implements IOut {

        private final List<String> lines = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();
        private final StringBuilder inlineBuffer = new StringBuilder();

        @Override
        public void show(String message) {
            inlineBuffer.append(message);
        }

        @Override
        public void showLine(String message) {
            if (inlineBuffer.length() > 0) {
                lines.add(inlineBuffer + message);
                inlineBuffer.setLength(0);
            } else {
                lines.add(message);
            }
        }

        @Override
        public void showError(String errorMessage) {
            errors.add(errorMessage);
        }

        private boolean containsLine(String fragment) {
            for (String line : lines) {
                if (line.contains(fragment)) {
                    return true;
                }
            }
            return false;
        }

        private void clear() {
            lines.clear();
            errors.clear();
            inlineBuffer.setLength(0);
        }
    }

    private static final class ScriptedIn implements IIn {

        private final Deque<String> inputs;
        private boolean closed;

        private ScriptedIn(String... lines) {
            this.inputs = new ArrayDeque<>(Arrays.asList(lines));
        }

        @Override
        public String nextLine() {
            if (inputs.isEmpty()) {
                throw new NoSuchElementException("Fin de entrada simulada.");
            }
            return inputs.removeFirst();
        }

        @Override
        public int nextInt() {
            try {
                return Integer.parseInt(nextLine().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "El valor ingresado no es un número entero válido."
                );
            }
        }

        @Override
        public double nextDouble() {
            try {
                return Double.parseDouble(nextLine().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "El valor ingresado no es un número decimal válido."
                );
            }
        }

        @Override
        public void close() {
            closed = true;
        }
    }
}
