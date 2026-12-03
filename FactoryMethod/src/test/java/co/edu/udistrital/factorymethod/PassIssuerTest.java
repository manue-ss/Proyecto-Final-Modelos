package co.edu.udistrital.factorymethod;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la creación de pases por perfil y
 * la validación de parámetros en {@link PassIssuer} y sus subclases.
 */
public class PassIssuerTest {

    private PassIssuer studentIssuer;
    private PassIssuer seniorIssuer;
    private PassIssuer touristIssuer;

    /**
     * Instancia los emisores de cada perfil antes de cada prueba.
     */
    @BeforeEach
    public void setUp() {
        studentIssuer = new StudentPassIssuer();
        seniorIssuer = new SeniorPassIssuer();
        touristIssuer = new TouristPassIssuer();
    }

    /**
     * Verifica que cada emisor cree el pase del perfil correspondiente con su
     * vigencia esperada.
     */
    @Test
    public void testIssuersCreateExpectedProfilePasses() {
        MobilityPass studentPass = studentIssuer.issuePass("101010", 3000.0);
        MobilityPass seniorPass = seniorIssuer.issuePass("202020", 2000.0);
        MobilityPass touristPass = touristIssuer.issuePass("303030", 6000.0);

        assertEquals("Estudiante", studentPass.getProfileName());
        assertEquals("Adulto Mayor", seniorPass.getProfileName());
        assertEquals("Visitante/Turistico", touristPass.getProfileName());
        assertTrue(touristPass.getValidityDescription().contains("3 dias"));
    }

    /**
     * Verifica que días de vigencia inválidos, documentos vacíos o saldos
     * negativos lancen {@link IllegalArgumentException}.
     */
    @Test
    public void testInvalidTouristIssuerDaysAndInvalidInputsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new TouristPassIssuer(0));
        assertThrows(IllegalArgumentException.class, () -> studentIssuer.issuePass("", 1000.0));
        assertThrows(IllegalArgumentException.class, () -> seniorIssuer.issuePass("202020", -500.0));
    }
}