package co.edu.udistrital.prototype;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias JUnit 5 para verificar la recuperación y clonación de
 * plantillas por clave en {@link TemplateRegistry}.
 */
public class TemplateRegistryTest {

    /**
     * Verifica que el registro recupera plantillas existentes sin distinguir
     * mayúsculas/minúsculas y entrega clones independientes.
     */
    @Test
    public void testRetrieveAndCloneFromRegistryByKey() {
        TemplateRegistry registry = new TemplateRegistry();

        ScheduleTemplate originalPeak = registry.getOriginalTemplate("PEAK");
        ScheduleTemplate clonedPeak = registry.cloneFromRegistry("peak");
        ScheduleTemplate clonedOffPeak = registry.cloneFromRegistry("OFF_PEAK");

        assertNotSame(originalPeak, clonedPeak);
        assertEquals(PeakSchedule.DEFAULT_NAME, clonedPeak.getTemplateName());
        assertEquals(OffPeakSchedule.DEFAULT_NAME, clonedOffPeak.getTemplateName());
        assertEquals(originalPeak.getSegments().size(), clonedPeak.getSegments().size());
    }

    /**
     * Verifica que consultar o clonar con claves inexistentes, vacías o nulas
     * lance {@link IllegalArgumentException}.
     */
    @Test
    public void testUnknownOrBlankKeyThrowsIllegalArgumentException() {
        TemplateRegistry registry = new TemplateRegistry();

        assertThrows(IllegalArgumentException.class, () -> registry.cloneFromRegistry("FESTIVO_NO_EXISTE"));
        assertThrows(IllegalArgumentException.class, () -> registry.cloneFromRegistry("   "));
        assertThrows(IllegalArgumentException.class, () -> registry.cloneFromRegistry(null));
    }
}