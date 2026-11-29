// Archivo: ExpressionTreeTest.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clase de pruebas unitarias segregada para validar exclusivamente los nodos del árbol AST
 * (TerminalTokenExpression, AndExpression, OrExpression, NotExpression) y el contexto TravelContext.
 */
public class ExpressionTreeTest {

    @Test
    public void testCompositeAstEvaluatesTruthTableAccurately() {
        IAccessExpression north = new TerminalTokenExpression("ZONA_NORTE");
        IAccessExpression offPeak = new TerminalTokenExpression("HORA_VALLE");
        IAccessExpression holiday = new TerminalTokenExpression("DIA_FESTIVO");

        IAccessExpression rule = new OrExpression(
                new AndExpression(north, offPeak),
                new NotExpression(holiday)
        );

        TravelContext northOffPeakHoliday = new TravelContext(
                "TULLAVE-101", "Portal Norte", "ZONA_NORTE", "HORA_VALLE", "DIA_FESTIVO"
        );
        TravelContext southPeakWorkday = new TravelContext(
                "TULLAVE-102", "Portal Sur", "ZONA_SUR", "HORA_PICO", "DIA_HABIL"
        );
        TravelContext southPeakHoliday = new TravelContext(
                "TULLAVE-103", "Restrepo", "ZONA_SUR", "HORA_PICO", "DIA_FESTIVO"
        );

        assertEquals("((ZONA_NORTE AND HORA_VALLE) OR (NOT DIA_FESTIVO))", rule.toGrammarString());
        assertTrue(rule.interpret(northOffPeakHoliday));
        assertTrue(rule.interpret(southPeakWorkday));
        assertFalse(rule.interpret(southPeakHoliday));
    }

    @Test
    public void testTravelContextNormalizesTokensAndReturnsRawDelimitedToString() {
        TravelContext context = new TravelContext(
                "tullave-201", "Calle 85", "zona norte", "hora valle", "dia habil"
        );
        String raw = context.toString();

        assertEquals("TULLAVE-201", context.getCardCode());
        assertTrue(context.hasToken("ZONA_NORTE"));
        assertTrue(context.hasToken("hora valle"));
        assertTrue(raw.contains(TravelContext.LINE_DELIMITER));
        assertFalse(raw.contains(System.lineSeparator()));
    }

    @Test
    public void testInvalidTerminalTokensAndContextInvariantsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new TerminalTokenExpression(null));
        assertThrows(IllegalArgumentException.class, () -> new TerminalTokenExpression("   "));
        assertThrows(IllegalArgumentException.class, () -> new TerminalTokenExpression("AND"));
        assertThrows(IllegalArgumentException.class, () -> new TerminalTokenExpression("or"));
        assertThrows(IllegalArgumentException.class, () -> new TerminalTokenExpression("NOT"));
        assertThrows(IllegalArgumentException.class, () -> new TerminalTokenExpression("("));
        assertThrows(IllegalArgumentException.class, () -> new TerminalTokenExpression(")"));
        assertThrows(IllegalArgumentException.class, () -> new TerminalTokenExpression("ZONA$NORTE"));

        assertThrows(IllegalArgumentException.class,
                () -> new TravelContext(null, "Portal Norte", "ZONA_NORTE", "HORA_VALLE", "DIA_HABIL"));
        assertThrows(IllegalArgumentException.class,
                () -> new TravelContext("   ", "Portal Norte", "ZONA_NORTE", "HORA_VALLE", "DIA_HABIL"));
        assertThrows(IllegalArgumentException.class,
                () -> new TravelContext("TULLAVE-01", "  ", "ZONA_NORTE", "HORA_VALLE", "DIA_HABIL"));
        assertThrows(IllegalArgumentException.class,
                () -> new TravelContext("TULLAVE-01", "Portal Norte", null, "HORA_VALLE", "DIA_HABIL"));
    }

    @Test
    public void testNullExpressionOperandsAndContextThrowException() {
        IAccessExpression terminal = new TerminalTokenExpression("ZONA_NORTE");

        assertThrows(IllegalArgumentException.class, () -> new AndExpression(null, terminal));
        assertThrows(IllegalArgumentException.class, () -> new AndExpression(terminal, null));
        assertThrows(IllegalArgumentException.class, () -> new OrExpression(null, terminal));
        assertThrows(IllegalArgumentException.class, () -> new OrExpression(terminal, null));
        assertThrows(IllegalArgumentException.class, () -> new NotExpression(null));

        assertThrows(IllegalArgumentException.class, () -> terminal.interpret(null));
        assertThrows(IllegalArgumentException.class, () -> new AndExpression(terminal, terminal).interpret(null));
        assertThrows(IllegalArgumentException.class, () -> new OrExpression(terminal, terminal).interpret(null));
        assertThrows(IllegalArgumentException.class, () -> new NotExpression(terminal).interpret(null));
    }
}
