package co.edu.udistrital.mediator;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la integracion de
 * {@link ClientMediator} con {@link IntersectionCoordinator} y
 * {@link LineBreakFormatter}.
 */
public class ClientMediatorTest {

    /**
     * Verifica que la salida cruda del mediador se formatee con
     * {@link LineBreakFormatter} sin dejar delimitadores pendientes.
     */
    @Test
    public void testMediatorFormattingWithLineBreakFormatter() {
        ClientMediator client = new ClientMediator();
        String raw = client.getCoordinator().requestGreenPass("PEATON");
        String formatted = LineBreakFormatter.format(raw, IntersectionMediator.FIELD_DELIMITER);

        assertFalse(raw.contains(System.lineSeparator()));
        assertTrue(formatted.contains(System.lineSeparator()));
        assertFalse(formatted.contains(IntersectionMediator.FIELD_DELIMITER));
    }

    /**
     * Verifica que construir {@link ClientMediator} con dependencias nulas lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullDependenciesThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ClientMediator(null, new IntersectionCoordinator()));
        assertThrows(IllegalArgumentException.class, () -> new ClientMediator(new IOFactory(), null));
    }
}