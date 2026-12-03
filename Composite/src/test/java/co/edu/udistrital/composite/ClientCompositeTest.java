package co.edu.udistrital.composite;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar el registro de pasajeros, el
 * reporte agregado y el formateo con {@link LineBreakFormatter} en
 * {@link ClientComposite}.
 */
public class ClientCompositeTest {

    /**
     * Verifica que registrar pasajeros en un anden actualice el total de la
     * zona y que {@link LineBreakFormatter} formatee el reporte crudo.
     */
    @Test
    public void testRegisterPassengersUpdatesZoneSummaryAndFormatsOutput() {
        ClientComposite client = new ClientComposite(new IOFactory());
        Zone zone = client.getRootZone();
        int initialOccupancy = zone.getCurrentOccupancy();
        Platform firstPlatform = client.getPlatforms().get(0);

        String rawReport = client.registerAndReport(firstPlatform, 10, zone);
        String formatted = LineBreakFormatter.format(rawReport, NetworkElement.FIELD_DELIMITER);

        assertEquals(initialOccupancy + 10, zone.getCurrentOccupancy());
        assertTrue(rawReport.contains(NetworkElement.FIELD_DELIMITER));
        assertFalse(rawReport.contains(System.lineSeparator()));
        assertTrue(formatted.contains(System.lineSeparator()));
        assertFalse(formatted.contains(NetworkElement.FIELD_DELIMITER));
    }

    /**
     * Verifica que pasar dependencias nulas o exceder el aforo del anden lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullTargetOrOverflowThrowsIllegalArgumentException() {
        ClientComposite client = new ClientComposite(new IOFactory());
        Platform platform = client.getPlatforms().get(0);

        assertThrows(IllegalArgumentException.class, () -> client.registerAndReport(null, 5, client.getRootZone()));
        assertThrows(IllegalArgumentException.class, () -> client.registerAndReport(platform, 5000, client.getRootZone()));
    }
}