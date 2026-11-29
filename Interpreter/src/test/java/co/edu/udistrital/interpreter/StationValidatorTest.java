// Archivo: StationValidatorTest.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clase de pruebas unitarias segregada para validar exclusivamente StationValidator,
 * el cambio dinámico de políticas y sus reportes crudos delimitados por el carácter de corte de línea.
 */
public class StationValidatorTest {

    private IRuleParser parser;
    private StationValidator validator;

    @BeforeEach
    public void setUp() {
        parser = new BooleanRuleParser();
        validator = new StationValidator(
                "VAL-EST-01",
                "Política Base Zona Norte / No Festivo",
                parser.parse("(ZONA_NORTE AND HORA_VALLE) OR NOT DIA_FESTIVO")
        );
    }

    @Test
    public void testInitialValidatorConfigurationAndRawToString() {
        assertEquals("VAL-EST-01", validator.getValidatorId());
        assertEquals("Política Base Zona Norte / No Festivo", validator.getActivePolicyName());
        assertEquals("((ZONA_NORTE AND HORA_VALLE) OR (NOT DIA_FESTIVO))",
                validator.getActiveExpression().toGrammarString());
        assertTrue(validator.toString().contains(TravelContext.LINE_DELIMITER));
    }

    @Test
    public void testHotPolicyUpdateAndRawDelimitedEvaluationReport() {
        IAccessExpression newTree = parser.parse("(ZONA_SUR OR ZONA_CENTRO) AND HORA_VALLE");
        validator.updatePolicy("Corredor Sur-Centro Hora Valle", newTree);

        TravelContext centerTrip = new TravelContext(
                "TULLAVE-201", "Museo Nacional", "ZONA_CENTRO", "HORA_VALLE", "DIA_HABIL"
        );
        TravelContext northTrip = new TravelContext(
                "TULLAVE-202", "Calle 100", "ZONA_NORTE", "HORA_VALLE", "DIA_HABIL"
        );

        String rawReport = validator.evaluateWithReport(centerTrip);

        assertTrue(validator.validateAccess(centerTrip));
        assertFalse(validator.validateAccess(northTrip));
        assertTrue(rawReport.contains(TravelContext.LINE_DELIMITER));
        assertFalse(rawReport.contains(System.lineSeparator()));
        assertTrue(rawReport.contains(StationValidator.DECISION_AUTHORIZED));
    }

    @Test
    public void testValidatorInvariantsThrowException() {
        IAccessExpression terminal = new TerminalTokenExpression("ZONA_NORTE");

        assertThrows(IllegalArgumentException.class, () -> new StationValidator(null, "Política", terminal));
        assertThrows(IllegalArgumentException.class, () -> new StationValidator("   ", "Política", terminal));
        assertThrows(IllegalArgumentException.class, () -> validator.updatePolicy("   ", terminal));
        assertThrows(IllegalArgumentException.class, () -> validator.updatePolicy("Política", null));
        assertThrows(IllegalArgumentException.class, () -> validator.validateAccess(null));
    }
}
