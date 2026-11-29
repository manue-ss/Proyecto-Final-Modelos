// Archivo: BooleanRuleParserTest.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clase de pruebas unitarias segregada para validar exclusivamente el analizador sintáctico
 * BooleanRuleParser (precedencia de operadores, paréntesis anidados y detección de errores léxicos/sintácticos).
 */
public class BooleanRuleParserTest {

    private IRuleParser parser;

    @BeforeEach
    public void setUp() {
        parser = new BooleanRuleParser();
    }

    @Test
    public void testOperatorPrecedenceNotOverAndOverOr() {
        IAccessExpression tree = parser.parse("ZONA_NORTE OR ZONA_SUR AND NOT DIA_FESTIVO");

        assertEquals(
                "(ZONA_NORTE OR (ZONA_SUR AND (NOT DIA_FESTIVO)))",
                tree.toGrammarString()
        );

        TravelContext northOnHoliday = new TravelContext(
                "TULLAVE-301", "Toberín", "ZONA_NORTE", "HORA_PICO", "DIA_FESTIVO"
        );
        TravelContext southOnHoliday = new TravelContext(
                "TULLAVE-302", "Olaya", "ZONA_SUR", "HORA_PICO", "DIA_FESTIVO"
        );
        TravelContext southOnWorkday = new TravelContext(
                "TULLAVE-303", "Olaya", "ZONA_SUR", "HORA_PICO", "DIA_HABIL"
        );

        assertTrue(tree.interpret(northOnHoliday));
        assertFalse(tree.interpret(southOnHoliday));
        assertTrue(tree.interpret(southOnWorkday));
    }

    @Test
    public void testDeeplyNestedParenthesesAndMultipleChainedNegations() {
        IAccessExpression nested = parser.parse("  ((( (zona_norte)  and  (hora_valle) )))  ");
        IAccessExpression doubleNegation = parser.parse("NOT NOT ZONA_NORTE");
        IAccessExpression tripleNegation = parser.parse("NOT (NOT (NOT ZONA_NORTE))");

        TravelContext northTrip = new TravelContext(
                "TULLAVE-501", "Virrey", "ZONA_NORTE", "HORA_VALLE", "DIA_HABIL"
        );

        assertEquals("(ZONA_NORTE AND HORA_VALLE)", nested.toGrammarString());
        assertTrue(nested.interpret(northTrip));
        assertTrue(doubleNegation.interpret(northTrip));
        assertFalse(tripleNegation.interpret(northTrip));
    }

    @Test
    public void testMalformedGrammarRulesThrowException() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(null));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("   "));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("()"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("(ZONA_NORTE AND HORA_VALLE"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("ZONA_NORTE AND HORA_VALLE)"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("ZONA_NORTE AND"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("ZONA_NORTE OR"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("AND HORA_VALLE"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("OR HORA_VALLE"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("NOT"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("ZONA_NORTE HORA_VALLE"));
    }
}
