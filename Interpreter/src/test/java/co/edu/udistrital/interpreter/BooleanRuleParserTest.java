package co.edu.udistrital.interpreter;

import co.edu.udistrital.interpreter.model.BooleanRuleParser;
import co.edu.udistrital.interpreter.model.IAccessExpression;
import co.edu.udistrital.interpreter.model.IRuleParser;
import co.edu.udistrital.interpreter.model.TravelContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para el analizador sintáctico BooleanRuleParser.
 */
public class BooleanRuleParserTest {

    private IRuleParser parser;

    @BeforeEach
    public void setUp() {
        parser = new BooleanRuleParser();
    }

    @Test
    public void testOperatorPrecedenceNotOverAndOverOr() {
        IAccessExpression tree = parser.parse(
                "ZONA_NORTE OR ZONA_SUR AND NOT DIA_FESTIVO"
        );

        assertEquals(
                "(ZONA_NORTE OR (ZONA_SUR AND (NOT DIA_FESTIVO)))",
                tree.toGrammarString()
        );

        TravelContext northOnHoliday = new TravelContext(
                "TULLAVE-301",
                "Toberín",
                "ZONA_NORTE",
                "HORA_PICO",
                "DIA_FESTIVO"
        );
        TravelContext southOnHoliday = new TravelContext(
                "TULLAVE-302",
                "Olaya",
                "ZONA_SUR",
                "HORA_PICO",
                "DIA_FESTIVO"
        );
        TravelContext southOnWorkday = new TravelContext(
                "TULLAVE-303",
                "Olaya",
                "ZONA_SUR",
                "HORA_PICO",
                "DIA_HABIL"
        );

        assertTrue(tree.interpret(northOnHoliday));
        assertFalse(tree.interpret(southOnHoliday));
        assertTrue(tree.interpret(southOnWorkday));
    }

    @Test
    public void testLeftAssociativityOnChainedBinaryOperators() {
        IAccessExpression chainedOr = parser.parse(
                "ZONA_NORTE OR ZONA_SUR OR ZONA_CENTRO"
        );
        IAccessExpression chainedAnd = parser.parse(
                "ZONA_NORTE AND HORA_VALLE AND DIA_HABIL"
        );

        assertEquals(
                "((ZONA_NORTE OR ZONA_SUR) OR ZONA_CENTRO)",
                chainedOr.toGrammarString()
        );
        assertEquals(
                "((ZONA_NORTE AND HORA_VALLE) AND DIA_HABIL)",
                chainedAnd.toGrammarString()
        );
    }

    @Test
    public void testDeeplyNestedParenthesesAndNegatedGroups() {
        IAccessExpression nested = parser.parse(
                "  ((( (zona_norte)  and  (hora_valle) )))  "
        );
        IAccessExpression doubleNegation = parser.parse("NOT NOT ZONA_NORTE");
        IAccessExpression tripleNegation = parser.parse(
                "NOT (NOT (NOT ZONA_NORTE))"
        );
        IAccessExpression negatedGroup = parser.parse(
                "NOT (ZONA_SUR OR DIA_FESTIVO)"
        );

        TravelContext northTrip = new TravelContext(
                "TULLAVE-501",
                "Virrey",
                "ZONA_NORTE",
                "HORA_VALLE",
                "DIA_HABIL"
        );
        TravelContext holidayTrip = new TravelContext(
                "TULLAVE-502",
                "Portal Norte",
                "ZONA_NORTE",
                "HORA_VALLE",
                "DIA_FESTIVO"
        );

        assertEquals("(ZONA_NORTE AND HORA_VALLE)", nested.toGrammarString());
        assertEquals(
                "(NOT (ZONA_SUR OR DIA_FESTIVO))",
                negatedGroup.toGrammarString()
        );
        assertTrue(nested.interpret(northTrip));
        assertTrue(doubleNegation.interpret(northTrip));
        assertFalse(tripleNegation.interpret(northTrip));
        assertTrue(negatedGroup.interpret(northTrip));
        assertFalse(negatedGroup.interpret(holidayTrip));
    }

    @Test
    public void testMalformedGrammarRulesThrowException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("   ")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("()")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("(ZONA_NORTE AND HORA_VALLE")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("ZONA_NORTE AND HORA_VALLE)")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("ZONA_NORTE AND")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("ZONA_NORTE OR")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("AND HORA_VALLE")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("OR HORA_VALLE")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("NOT")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("NOT AND ZONA_NORTE")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("(NOT)")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("ZONA_NORTE AND OR HORA_VALLE")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("ZONA_NORTE HORA_VALLE")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("ZONA$NORTE")
        );
    }
}
