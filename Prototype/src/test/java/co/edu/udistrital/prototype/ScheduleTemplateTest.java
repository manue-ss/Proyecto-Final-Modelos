package co.edu.udistrital.prototype;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la clonación profunda, el
 * aislamiento de tramos y las reglas de validación en {@link ScheduleTemplate}.
 */
public class ScheduleTemplateTest {

    /**
     * Verifica que clonar una plantilla genera una instancia distinta y que
     * modificar intervalos o tramos en el clon no altera la plantilla original.
     */
    @Test
    public void testCloneProducesDistinctInstanceAndDeeplyIsolatedSegments() {
        ScheduleTemplate original = new PeakSchedule(
                5,
                List.of(new TimeSegment("06:00", "07:30", "Portal Norte - Calle 100"))
        );

        ScheduleTemplate clone = original.cloneTemplate();
        clone.setDispatchIntervalMinutes(8);
        clone.addSegment("07:30", "09:00", "Desvío Carrera 30");
        clone.updateSegmentSection(0, "Portal Norte - Calle 80 (Ajustado)");

        assertNotSame(original, clone);
        assertEquals(5, original.getDispatchIntervalMinutes());
        assertEquals(8, clone.getDispatchIntervalMinutes());
        assertEquals(1, original.getSegments().size());
        assertEquals(2, clone.getSegments().size());
        assertEquals("Portal Norte - Calle 100", original.getSegments().get(0).getCorridorSection());
        assertNotEquals(original.getSegments().get(0).getCorridorSection(), clone.getSegments().get(0).getCorridorSection());
        assertTrue(clone.toRawString().contains(ScheduleTemplate.FIELD_DELIMITER));
        assertFalse(clone.toRawString().contains(System.lineSeparator()));
    }

    /**
     * Verifica que asignar un intervalo de despacho menor o igual a cero lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testInvalidDispatchIntervalThrowsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OffPeakSchedule(0, List.of())
        );

        ScheduleTemplate peak = new PeakSchedule(4, List.of());
        assertThrows(
                IllegalArgumentException.class,
                () -> peak.setDispatchIntervalMinutes(-3)
        );
    }
}