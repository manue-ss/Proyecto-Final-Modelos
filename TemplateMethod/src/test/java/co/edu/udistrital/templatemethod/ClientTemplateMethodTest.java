package co.edu.udistrital.templatemethod;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la integracion de
 * {@link ClientTemplateMethod} con {@link PassSettlementTemplate} y
 * {@link LineBreakFormatter}.
 */
public class ClientTemplateMethodTest {

    /**
     * Verifica que el comprobante crudo se formatee con
     * {@link LineBreakFormatter} sin dejar delimitadores pendientes.
     */
    @Test
    public void testClientTemplateMethodFormattingWithLineBreakFormatter() {
        ClientTemplateMethod client = new ClientTemplateMethod(new IOFactory(), new StudentPassSettlement());
        String raw = client.getSettlement().settle("Laura Diaz", 80000.0);
        String formatted = LineBreakFormatter.format(raw, PassSettlementTemplate.FIELD_DELIMITER);

        assertFalse(raw.contains(System.lineSeparator()));
        assertTrue(formatted.contains(System.lineSeparator()));
        assertFalse(formatted.contains(PassSettlementTemplate.FIELD_DELIMITER));
    }

    /**
     * Verifica que construir {@link ClientTemplateMethod} con dependencias nulas
     * lance {@link IllegalArgumentException}.
     */
    @Test
    public void testNullDependenciesThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ClientTemplateMethod(null, new MonthlyPassSettlement()));
        assertThrows(IllegalArgumentException.class, () -> new ClientTemplateMethod(new IOFactory(), null));
    }
}