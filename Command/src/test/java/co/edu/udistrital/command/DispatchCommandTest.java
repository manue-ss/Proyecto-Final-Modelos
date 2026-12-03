package co.edu.udistrital.command;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la ejecucion de comandos sobre el
 * receptor, la restauracion exacta con {@code undo()}, multiples deshacer
 * consecutivos y los errores con historial vacio o comando nulo.
 */
public class DispatchCommandTest {

    private TerminalPlatformReceiver receiver;
    private DispatchInvoker invoker;

    /**
     * Inicializa el receptor y el invocador antes de cada prueba.
     */
    @BeforeEach
    public void setUp() {
        receiver = new TerminalPlatformReceiver();
        invoker = new DispatchInvoker();
    }

    /**
     * Verifica que ejecutar un comando cambie el estado del receptor y que
     * {@code undo()} restaure el estado previo exacto.
     */
    @Test
    public void testExecuteChangesReceiverStateAndUndoRestoresExactPreviousState() {
        assertEquals("SIN_RUTA", receiver.getRouteForPlatform("ANDEN-1"));

        String rawExec = invoker.executeCommand(new AssignPlatformCommand(receiver, "ANDEN-1", "T12"));
        assertEquals("T12", receiver.getRouteForPlatform("ANDEN-1"));
        assertTrue(rawExec.contains(TransitCommand.FIELD_DELIMITER));
        assertFalse(rawExec.contains(System.lineSeparator()));

        String rawUndo = invoker.undoLast();
        assertEquals("SIN_RUTA", receiver.getRouteForPlatform("ANDEN-1"));
        assertTrue(rawUndo.contains("DESHACER_ASIGNACION"));
    }

    /**
     * Verifica multiples ejecuciones y multiples {@code undo()} consecutivos en
     * orden LIFO sobre rutas y desvios.
     */
    @Test
    public void testMultipleConsecutiveUndoRestoresHistoryInLifoOrder() {
        invoker.executeCommand(new AssignPlatformCommand(receiver, "ANDEN-1", "T12"));
        invoker.executeCommand(new AssignPlatformCommand(receiver, "ANDEN-1", "A60"));
        invoker.executeCommand(new SetDetourCommand(receiver, "ANDEN-1", "DESVIO-80"));

        assertEquals("A60", receiver.getRouteForPlatform("ANDEN-1"));
        assertEquals("DESVIO-80", receiver.getDetourForPlatform("ANDEN-1"));
        assertEquals(3, invoker.getHistorySize());

        invoker.undoLast();
        assertEquals("NINGUNO", receiver.getDetourForPlatform("ANDEN-1"));
        assertEquals("A60", receiver.getRouteForPlatform("ANDEN-1"));

        invoker.undoLast();
        assertEquals("T12", receiver.getRouteForPlatform("ANDEN-1"));

        invoker.undoLast();
        assertEquals("SIN_RUTA", receiver.getRouteForPlatform("ANDEN-1"));
        assertFalse(invoker.canUndo());
    }

    /**
     * Verifica que deshacer con historial vacio o ejecutar un comando nulo
     * lance la excepcion correspondiente.
     */
    @Test
    public void testUndoOnEmptyHistoryOrNullCommandThrowsException() {
        assertThrows(IllegalStateException.class, () -> invoker.undoLast());
        assertThrows(IllegalArgumentException.class, () -> invoker.executeCommand(null));
    }
}