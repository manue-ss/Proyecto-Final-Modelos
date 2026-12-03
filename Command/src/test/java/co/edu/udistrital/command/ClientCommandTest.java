package co.edu.udistrital.command;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la integracion de
 * {@link ClientCommand} con {@link DispatchInvoker} y
 * {@link LineBreakFormatter}.
 */
public class ClientCommandTest {

    /**
     * Verifica la ejecucion y deshacer de ordenes a traves de los componentes
     * de {@link ClientCommand} y el formateo con {@link LineBreakFormatter}.
     */
    @Test
    public void testClientInvokerExecutionAndFormatting() {
        ClientCommand client = new ClientCommand();
        String raw = client.getInvoker().executeCommand(
                new SetDetourCommand(client.getReceiver(), "ANDEN-2", "OBRA-NORTE")
        );
        String formatted = LineBreakFormatter.format(raw, TransitCommand.FIELD_DELIMITER);

        assertEquals("OBRA-NORTE", client.getReceiver().getDetourForPlatform("ANDEN-2"));
        assertTrue(raw.contains(TransitCommand.FIELD_DELIMITER));
        assertFalse(raw.contains(System.lineSeparator()));
        assertTrue(formatted.contains(System.lineSeparator()));
        assertFalse(formatted.contains(TransitCommand.FIELD_DELIMITER));

        client.getInvoker().undoLast();
        assertEquals("NINGUNO", client.getReceiver().getDetourForPlatform("ANDEN-2"));
    }

    /**
     * Verifica que pasar dependencias nulas a {@link ClientCommand} lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullDependenciesThrowIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ClientCommand(null, new TerminalPlatformReceiver(), new DispatchInvoker())
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new ClientCommand(new IOFactory(), null, new DispatchInvoker())
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new ClientCommand(new IOFactory(), new TerminalPlatformReceiver(), null)
        );
    }
}