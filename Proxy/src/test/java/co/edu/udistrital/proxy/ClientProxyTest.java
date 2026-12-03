package co.edu.udistrital.proxy;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la integracion de {@link ClientProxy}
 * con {@link RouteCatalog} y {@link LineBreakFormatter}.
 */
public class ClientProxyTest {

    /**
     * Verifica que las respuestas crudas del proxy se formateen correctamente
     * con {@link LineBreakFormatter} sin dejar delimitadores pendientes.
     */
    @Test
    public void testProxyOutputFormattingWithLineBreakFormatter() {
        ClientProxy client = new ClientProxy(new IOFactory(), new RouteCatalogProxy(new RealRouteCatalog()));
        String rawInfo = client.getCatalog().getRouteInfo("A60");
        String formatted = LineBreakFormatter.format(rawInfo, RouteCatalog.FIELD_DELIMITER);

        assertFalse(rawInfo.contains(System.lineSeparator()));
        assertTrue(formatted.contains(System.lineSeparator()));
        assertFalse(formatted.contains(RouteCatalog.FIELD_DELIMITER));
    }

    /**
     * Verifica que construir {@link ClientProxy} con dependencias nulas lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullDependenciesThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ClientProxy(null, new RouteCatalogProxy(new RealRouteCatalog())));
        assertThrows(IllegalArgumentException.class, () -> new ClientProxy(new IOFactory(), null));
    }
}