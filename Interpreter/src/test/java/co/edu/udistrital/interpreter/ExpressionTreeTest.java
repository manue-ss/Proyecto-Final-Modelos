package co.edu.udistrital.interpreter;

import co.edu.udistrital.interpreter.model.AndExpression;
import co.edu.udistrital.interpreter.model.IAccessExpression;
import co.edu.udistrital.interpreter.model.NotExpression;
import co.edu.udistrital.interpreter.model.OrExpression;
import co.edu.udistrital.interpreter.model.TerminalTokenExpression;
import co.edu.udistrital.interpreter.model.TravelContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para los nodos del árbol de expresiones y el registro
 * TravelContext.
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
                "TULLAVE-101",
                "Portal Norte",
                "ZONA_NORTE",
                "HORA_VALLE",
                "DIA_FESTIVO"
        );
        TravelContext southPeakWorkday = new TravelContext(
                "TULLAVE-102",
                "Portal Sur",
                "ZONA_SUR",
                "HORA_PICO",
                "DIA_HABIL"
        );
        TravelContext southPeakHoliday = new TravelContext(
                "TULLAVE-103",
                "Restrepo",
                "ZONA_SUR",
                "HORA_PICO",
                "DIA_FESTIVO"
        );

        assertEquals(
                "((ZONA_NORTE AND HORA_VALLE) OR (NOT DIA_FESTIVO))",
                rule.toGrammarString()
        );
        assertTrue(rule.interpret(northOffPeakHoliday));
        assertTrue(rule.interpret(southPeakWorkday));
        assertFalse(rule.interpret(southPeakHoliday));
    }

    @Test
    public void testTravelContextNormalizesTokensAndSupportsValueEquality() {
        TravelContext context = new TravelContext(
                "  tullave-201 ",
                "  Calle 85  ",
                "zona   norte",
                "hora  valle",
                "dia habil"
        );
        TravelContext equivalent = new TravelContext(
                "TULLAVE-201",
                "Calle 85",
                "ZONA_NORTE",
                "HORA_VALLE",
                "DIA_HABIL"
        );

        assertEquals("TULLAVE-201", context.cardCode());
        assertEquals("Calle 85", context.stationName());
        assertEquals("ZONA_NORTE", context.fareZone());
        assertEquals("HORA_VALLE", context.timeSlot());
        assertEquals("DIA_HABIL", context.dayType());
        assertEquals(equivalent, context);
        assertTrue(context.hasToken("ZONA_NORTE"));
        assertTrue(context.hasToken("hora   valle"));
        assertFalse(context.hasToken("DIA_FESTIVO"));
    }

    @Test
    public void testInvalidTerminalAndContextTokensThrowException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerminalTokenExpression(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerminalTokenExpression("   ")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerminalTokenExpression("AND")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerminalTokenExpression("or")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerminalTokenExpression("NOT")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerminalTokenExpression("(")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerminalTokenExpression(")")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerminalTokenExpression("ZONA$NORTE")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new TravelContext(
                        null, "Portal Norte", "ZONA_NORTE", "HORA_VALLE",
                        "DIA_HABIL"
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TravelContext(
                        "   ", "Portal Norte", "ZONA_NORTE", "HORA_VALLE",
                        "DIA_HABIL"
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TravelContext(
                        "TULLAVE-01", "  ", "ZONA_NORTE", "HORA_VALLE",
                        "DIA_HABIL"
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TravelContext(
                        "TULLAVE-01", "Portal Norte", null, "HORA_VALLE",
                        "DIA_HABIL"
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TravelContext(
                        "TULLAVE-01", "Portal Norte", "ZONA$NORTE",
                        "HORA_VALLE", "DIA_HABIL"
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TravelContext(
                        "TULLAVE-01", "Portal Norte", "ZONA-1", "HORA_VALLE",
                        "DIA_HABIL"
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TravelContext(
                        "TULLAVE-01", "Portal Norte", "AND", "HORA_VALLE",
                        "DIA_HABIL"
                )
        );

        TravelContext validContext = new TravelContext(
                "TULLAVE-01",
                "Portal Norte",
                "ZONA_NORTE",
                "HORA_VALLE",
                "DIA_HABIL"
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> validContext.hasToken("ZONA$NORTE")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> validContext.hasToken("NOT")
        );
    }

    @Test
    public void testNullExpressionOperandsAndContextThrowException() {
        IAccessExpression terminal = new TerminalTokenExpression("ZONA_NORTE");

        assertThrows(
                IllegalArgumentException.class,
                () -> new AndExpression(null, terminal)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new AndExpression(terminal, null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrExpression(null, terminal)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrExpression(terminal, null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new NotExpression(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> terminal.interpret(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new AndExpression(terminal, terminal).interpret(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrExpression(terminal, terminal).interpret(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new NotExpression(terminal).interpret(null)
        );
    }
}
