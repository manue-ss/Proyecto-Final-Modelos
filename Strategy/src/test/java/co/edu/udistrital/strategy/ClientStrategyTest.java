package co.edu.udistrital.strategy;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la integracion de
 * {@link ClientStrategy} con {@link FareCalculator} y
 * {@link LineBreakFormatter}.
 */
public class ClientStrategyTest {

    /**
     * Verifica que el resumen crudo del calculador se formatee con
     * {@link LineBreakFormatter} sin dejar delimitadores pendientes.
     */
    @Test
    public void testClientStrategyFormattingWithLineBreakFormatter() {
        ClientStrategy client = new ClientStrategy();
        String raw = client.getCalculator().calculateRawSummary(6.0, 2);
        String formatted = LineBreakFormatter.format(raw, FareStrategy.FIELD_DELIMITER);

        assertFalse(raw.contains(System.lineSeparator()));
        assertTrue(formatted.contains(System.lineSeparator()));
        assertFalse(formatted.contains(FareStrategy.FIELD_DELIMITER));
    }

    /**
     * Verifica que construir {@link ClientStrategy} con dependencias nulas lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullDependenciesThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ClientStrategy(null, new FareCalculator()));
        assertThrows(IllegalArgumentException.class, () -> new ClientStrategy(new IOFactory(), null));
    }
}