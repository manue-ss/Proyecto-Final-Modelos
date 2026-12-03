package co.edu.udistrital.interpreter;

import co.edu.udistrital.interpreter.model.BooleanRuleParser;
import co.edu.udistrital.interpreter.model.CustomEvaluation;
import co.edu.udistrital.interpreter.model.EvaluationResult;
import co.edu.udistrital.interpreter.model.IRuleParser;
import co.edu.udistrital.interpreter.model.PolicySnapshot;
import co.edu.udistrital.interpreter.model.StationValidator;
import co.edu.udistrital.interpreter.model.TravelContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para StationValidator y sus registros de resultado.
 */
public class StationValidatorTest {

    private IRuleParser parser;
    private StationValidator validator;

    @BeforeEach
    public void setUp() {
        parser = new BooleanRuleParser();
        validator = new StationValidator(
                "VAL-TEST-01",
                "Política Base Zona Norte / No Festivo",
                "(ZONA_NORTE AND HORA_VALLE) OR NOT DIA_FESTIVO",
                parser
        );
    }

    @Test
    public void testInitialValidatorConfigurationAndPolicySnapshotTrimming() {
        PolicySnapshot snapshot = validator.getActivePolicy();
        PolicySnapshot padded = new PolicySnapshot(
                "  VAL-TEST-01 ",
                " Política Base ",
                " (ZONA_NORTE AND HORA_VALLE) "
        );

        assertEquals("VAL-TEST-01", snapshot.validatorId());
        assertEquals(
                "Política Base Zona Norte / No Festivo",
                snapshot.policyName()
        );
        assertEquals(
                "((ZONA_NORTE AND HORA_VALLE) OR (NOT DIA_FESTIVO))",
                snapshot.canonicalGrammar()
        );
        assertEquals("VAL-TEST-01", padded.validatorId());
        assertEquals("Política Base", padded.policyName());
        assertEquals(
                "(ZONA_NORTE AND HORA_VALLE)",
                padded.canonicalGrammar()
        );
    }

    @Test
    public void testHotPolicyUpdateAndAdHocEvaluationWithValueEquality() {
        PolicySnapshot updated = validator.updatePolicy(
                "Corredor Sur-Centro Hora Valle",
                "(ZONA_SUR OR ZONA_CENTRO) AND HORA_VALLE"
        );

        EvaluationResult authorized = validator.evaluateAdHocTrip(
                "TULLAVE-201",
                "Museo Nacional",
                "ZONA_CENTRO",
                "HORA_VALLE",
                "DIA_HABIL"
        );
        EvaluationResult repeated = validator.evaluateAdHocTrip(
                "tullave-201",
                "Museo Nacional",
                "zona centro",
                "hora valle",
                "dia habil"
        );
        EvaluationResult denied = validator.evaluateAdHocTrip(
                "TULLAVE-202",
                "Calle 100",
                "ZONA_NORTE",
                "HORA_VALLE",
                "DIA_HABIL"
        );

        assertEquals(updated, authorized.policy());
        assertEquals(repeated, authorized);
        assertTrue(authorized.authorized());
        assertEquals(
                "((ZONA_SUR OR ZONA_CENTRO) AND HORA_VALLE)",
                authorized.policy().canonicalGrammar()
        );
        assertFalse(denied.authorized());
        assertTrue(validator.getRegisteredTrips().isEmpty());
    }

    @Test
    public void testTripRegistrationBulkEvaluationAndCustomRule() {
        assertTrue(validator.evaluateAllRegisteredTrips().isEmpty());

        TravelContext first = validator.registerTrip(
                "tullave-10",
                "Portal Norte",
                "ZONA_NORTE",
                "HORA_VALLE",
                "DIA_FESTIVO"
        );
        TravelContext second = validator.registerTrip(
                "TULLAVE-20",
                "Restrepo",
                "ZONA_SUR",
                "HORA_PICO",
                "DIA_FESTIVO"
        );

        List<TravelContext> registered = validator.getRegisteredTrips();
        assertEquals(2, registered.size());
        assertEquals(first, registered.get(0));
        assertThrows(
                UnsupportedOperationException.class,
                () -> registered.add(second)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> validator.registerTrip(
                        "TULLAVE-10",
                        "Calle 100",
                        "ZONA_NORTE",
                        "HORA_PICO",
                        "DIA_HABIL"
                )
        );

        EvaluationResult firstResult = validator.evaluateRegisteredTrip(
                "TULLAVE-10"
        );
        EvaluationResult secondResult = validator.evaluateRegisteredTrip(
                "tullave-20"
        );
        assertTrue(firstResult.authorized());
        assertFalse(secondResult.authorized());

        List<EvaluationResult> allResults =
                validator.evaluateAllRegisteredTrips();
        assertEquals(2, allResults.size());
        assertTrue(allResults.get(0).authorized());
        assertFalse(allResults.get(1).authorized());

        CustomEvaluation custom = validator.evaluateCustomRule(
                "HORA_NOCTURNA OR DIA_FESTIVO",
                "TULLAVE-30",
                "Banderas",
                "ZONA_OCCIDENTE",
                "HORA_PICO",
                "DIA_FESTIVO"
        );
        assertTrue(custom.authorized());
        assertEquals(
                "(HORA_NOCTURNA OR DIA_FESTIVO)",
                custom.canonicalGrammar()
        );
        assertEquals(
                "((ZONA_NORTE AND HORA_VALLE) OR (NOT DIA_FESTIVO))",
                validator.getActivePolicy().canonicalGrammar()
        );
    }

    @Test
    public void testValidatorAndRecordInvariantsThrowException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new StationValidator(
                        null, "Política", "ZONA_NORTE", parser
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new StationValidator(
                        "   ", "Política", "ZONA_NORTE", parser
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new StationValidator(
                        "VAL-1", "   ", "ZONA_NORTE", parser
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new StationValidator(
                        "VAL-1", "Política", "(ZONA", parser
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new StationValidator(
                        "VAL-1", "Política", "ZONA_NORTE", null
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.updatePolicy("   ", "ZONA_NORTE")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> validator.updatePolicy("Política", "AND")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> validator.evaluateRegisteredTrip("   ")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> validator.evaluateRegisteredTrip("NO-EXISTE")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new PolicySnapshot(" ", "Política", "A")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new PolicySnapshot("VAL-1", "", "A")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new PolicySnapshot("VAL-1", "Política", null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new EvaluationResult(
                        null,
                        new TravelContext(
                                "T-1", "S-1", "ZONA_NORTE", "HORA_VALLE",
                                "DIA_HABIL"
                        ),
                        true
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new EvaluationResult(
                        validator.getActivePolicy(), null, true
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new CustomEvaluation(
                        " ",
                        new TravelContext(
                                "T-1", "S-1", "ZONA_NORTE", "HORA_VALLE",
                                "DIA_HABIL"
                        ),
                        true
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new CustomEvaluation("ZONA_NORTE", null, true)
        );
    }
}
