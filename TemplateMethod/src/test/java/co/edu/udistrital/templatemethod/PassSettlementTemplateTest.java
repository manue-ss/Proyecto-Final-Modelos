package co.edu.udistrital.templatemethod;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la ejecucion ordenada de pasos, los
 * totales diferenciados por subclase, que el metodo plantilla {@code settle}
 * sea {@code final} y los errores con monto menor o igual a cero o titular
 * vacio.
 */
public class PassSettlementTemplateTest {

    /**
     * Verifica la ejecucion ordenada de los pasos del metodo plantilla en
     * todas las subclases.
     */
    @Test
    public void testOrderedExecutionOfTemplateSteps() {
        List<String> expectedSteps = List.of(
                "VALIDATE_HOLDER_AND_AMOUNT",
                "CALCULATE_PASS_ADJUSTMENT",
                "APPLY_ADMINISTRATIVE_SURCHARGE",
                "EMIT_RECEIPT"
        );

        PassSettlementTemplate monthly = new MonthlyPassSettlement();
        monthly.settle("Ana Gomez", 100000.0);
        assertEquals(expectedSteps, monthly.getExecutedSteps());

        PassSettlementTemplate student = new StudentPassSettlement();
        student.settle("Carlos Ruiz", 100000.0);
        assertEquals(expectedSteps, student.getExecutedSteps());

        PassSettlementTemplate corporate = new CorporatePassSettlement();
        corporate.settle("Empresa Sur", 100000.0);
        assertEquals(expectedSteps, corporate.getExecutedSteps());
    }

    /**
     * Verifica los totales diferenciados calculados por cada subclase sobre un
     * mismo monto base.
     */
    @Test
    public void testDifferentiatedTotalsBySubclass() {
        String monthlyReceipt = new MonthlyPassSettlement().settle("Ana Gomez", 100000.0);
        String studentReceipt = new StudentPassSettlement().settle("Carlos Ruiz", 100000.0);
        String corporateReceipt = new CorporatePassSettlement().settle("Empresa Sur", 100000.0);

        assertTrue(monthlyReceipt.contains("Total Final: $91500"));
        assertTrue(studentReceipt.contains("Total Final: $65000"));
        assertTrue(corporateReceipt.contains("Total Final: $88000"));
        assertFalse(monthlyReceipt.contains(System.lineSeparator()));
    }

    /**
     * Verifica mediante reflexion que el metodo plantilla {@code settle} esta
     * declarado como {@code final}.
     *
     * @throws NoSuchMethodException si no se encuentra el metodo {@code settle}
     */
    @Test
    public void testTemplateMethodSettleIsFinal() throws NoSuchMethodException {
        Method settleMethod = PassSettlementTemplate.class.getMethod("settle", String.class, double.class);
        assertTrue(Modifier.isFinal(settleMethod.getModifiers()));
    }

    /**
     * Verifica que un monto menor o igual a cero o un titular nulo/vacio
     * lance {@link IllegalArgumentException}.
     */
    @Test
    public void testInvalidAmountOrEmptyHolderThrowsIllegalArgumentException() {
        PassSettlementTemplate template = new MonthlyPassSettlement();
        assertThrows(IllegalArgumentException.class, () -> template.settle("", 50000.0));
        assertThrows(IllegalArgumentException.class, () -> template.settle("   ", 50000.0));
        assertThrows(IllegalArgumentException.class, () -> template.settle(null, 50000.0));
        assertThrows(IllegalArgumentException.class, () -> template.settle("Daniel", 0.0));
        assertThrows(IllegalArgumentException.class, () -> template.settle("Daniel", -10000.0));
    }
}