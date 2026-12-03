package co.edu.udistrital.state;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la integracion de
 * {@link ClientState} con {@link CardVendingMachine} y
 * {@link LineBreakFormatter}.
 */
public class ClientStateTest {

    /**
     * Verifica que el formateo de salidas crudas con
     * {@link LineBreakFormatter} elimine delimitadores y agregue saltos de
     * linea.
     */
    @Test
    public void testClientStateFormattingWithLineBreakFormatter() {
        ClientState client = new ClientState();
        String raw = client.getMachine().buyCard();
        String formatted = LineBreakFormatter.format(raw, MachineState.FIELD_DELIMITER);

        assertFalse(raw.contains(System.lineSeparator()));
        assertTrue(formatted.contains(System.lineSeparator()));
        assertFalse(formatted.contains(MachineState.FIELD_DELIMITER));
    }

    /**
     * Verifica que construir {@link ClientState} con dependencias nulas lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullDependenciesThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ClientState(null, new CardVendingMachine(1)));
        assertThrows(IllegalArgumentException.class, () -> new ClientState(new IOFactory(), null));
    }
}