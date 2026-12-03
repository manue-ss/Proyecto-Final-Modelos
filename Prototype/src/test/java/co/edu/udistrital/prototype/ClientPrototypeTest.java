package co.edu.udistrital.prototype;

import co.edu.udistrital.io.view.IOFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la clonación, personalización,
 * comparación entre original y clon, y validación de dependencias nulas en
 * {@link ClientPrototype}.
 */
public class ClientPrototypeTest {

    /**
     * Verifica que clonar y personalizar una plantilla no altere el prototipo
     * original registrado y que el reporte refleje los valores actualizados.
     */
    @Test
    public void testCloneCustomizeAndCompareOriginalVsClone() {
        TemplateRegistry registry = new TemplateRegistry();
        ScheduleTemplate original = registry.getOriginalTemplate("OFF_PEAK");
        ScheduleTemplate clone = registry.cloneFromRegistry("OFF_PEAK");
        clone.setDispatchIntervalMinutes(15);

        ClientPrototype client = new ClientPrototype();
        String customizedRaw = client.cloneAndCustomize(
                "PEAK",
                6,
                "09:00",
                "10:00",
                "Tramo Festivo Avenida Jiménez"
        );
        String comparison = client.compareOriginalVsClone("OFF_PEAK", clone);

        assertNotSame(original, clone);
        assertEquals(10, original.getDispatchIntervalMinutes());
        assertEquals(15, clone.getDispatchIntervalMinutes());
        assertTrue(customizedRaw.contains("Intervalo: 6 min"));
        assertTrue(customizedRaw.contains("Tramo Festivo Avenida Jiménez"));
        assertTrue(comparison.contains("Intervalo: 10 min"));
        assertTrue(comparison.contains("Intervalo: 15 min"));
    }

    /**
     * Verifica que pasar dependencias nulas a los constructores internos de
     * {@link ClientPrototype} lance {@link IllegalArgumentException}.
     */
    @Test
    public void testNullDependenciesThrowIllegalArgumentException() {
        TemplateRegistry registry = new TemplateRegistry();
        IOFactory ioFactory = new IOFactory();

        assertThrows(
                IllegalArgumentException.class,
                () -> new ClientPrototype(null, ioFactory)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new ClientPrototype(registry, null)
        );
    }
}