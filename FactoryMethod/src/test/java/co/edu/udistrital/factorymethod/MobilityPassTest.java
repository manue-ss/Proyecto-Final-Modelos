package co.edu.udistrital.factorymethod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar los cálculos de cobro, formatos y
 * validaciones de datos en {@link MobilityPass} y sus subclases.
 */
public class MobilityPassTest {

    /**
     * Verifica los atributos, tarifas, totales y formato crudo delimitado de
     * {@link StudentPass}.
     */
    @Test
    public void testStudentPassCalculationsAndRawFormat() {
        MobilityPass pass = new StudentPass(" 100123456 ", 5000.0);
        String raw = pass.toString();

        assertEquals("100123456", pass.getHolderDocument());
        assertEquals("Estudiante", pass.getProfileName());
        assertEquals("Vigencia Semestral", pass.getValidityDescription());
        assertEquals(StudentPass.SUBSIDIZED_FARE, pass.getFareRate());
        assertEquals(StudentPass.STUDENT_ACTIVATION_FEE, pass.getActivationFee());
        assertEquals(5000.0, pass.getInitialBalance());
        assertEquals(StudentPass.STUDENT_ACTIVATION_FEE + 5000.0, pass.getTotalCharge());
        assertTrue(raw.contains(MobilityPass.FIELD_DELIMITER));
        assertFalse(raw.contains(System.lineSeparator()));
    }

    /**
     * Verifica el cálculo de cargos y descripciones de vigencia para
     * {@link SeniorPass} y {@link TouristPass}.
     */
    @Test
    public void testSeniorAndTouristPassCalculations() {
        MobilityPass senior = new SeniorPass("200987654", 4000.0);
        MobilityPass tourist = new TouristPass("300555444", 10000.0, 4);

        assertEquals("Adulto Mayor", senior.getProfileName());
        assertEquals(SeniorPass.SENIOR_ACTIVATION_FEE + 4000.0, senior.getTotalCharge());
        assertEquals("Visitante/Turistico", tourist.getProfileName());
        assertEquals("Vigencia 4 dias (Tarifa Plana)", tourist.getValidityDescription());
        assertEquals(TouristPass.TOURIST_ACTIVATION_FEE + 10000.0, tourist.getTotalCharge());
    }

    /**
     * Verifica que documentos vacíos o nulos, saldos negativos o vigencias no
     * positivas lancen {@link IllegalArgumentException}.
     */
    @Test
    public void testInvalidPassDataThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new StudentPass(null, 2000.0));
        assertThrows(IllegalArgumentException.class, () -> new StudentPass("", 2000.0));
        assertThrows(IllegalArgumentException.class, () -> new StudentPass("   ", 2000.0));
        assertThrows(IllegalArgumentException.class, () -> new StudentPass("100123", -1.0));
        assertThrows(IllegalArgumentException.class, () -> new TouristPass("100123", 2000.0, 0));
        assertThrows(IllegalArgumentException.class, () -> new TouristPass("100123", 2000.0, -2));
    }
}