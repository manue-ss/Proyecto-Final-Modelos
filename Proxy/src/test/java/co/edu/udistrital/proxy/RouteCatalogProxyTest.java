package co.edu.udistrital.proxy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la cache de lecturas repetidas,
 * el control de acceso por rol en escrituras y las validaciones de entrada en
 * {@link RouteCatalogProxy}.
 */
public class RouteCatalogProxyTest {

    private RealRouteCatalog realCatalog;
    private RouteCatalogProxy proxy;

    /**
     * Inicializa el catalogo real y el proxy antes de cada prueba.
     */
    @BeforeEach
    public void setUp() {
        realCatalog = new RealRouteCatalog();
        proxy = new RouteCatalogProxy(realCatalog);
    }

    /**
     * Verifica que las lecturas repetidas de una misma ruta utilicen la cache
     * y eviten re-consultar {@link RealRouteCatalog}.
     */
    @Test
    public void testRepeatedReadsUseCacheWithoutRequeryingRealCatalog() {
        String firstRead = proxy.getRouteInfo("T12");
        String secondRead = proxy.getRouteInfo("t12");

        assertTrue(firstRead.contains("Cache: MISS"));
        assertTrue(secondRead.contains("Cache: HIT"));
        assertFalse(secondRead.contains(System.lineSeparator()));
        assertEquals(1, realCatalog.getCentralReadCount());
        assertEquals(1, proxy.getCacheHits());
    }

    /**
     * Verifica que un rol no autorizado ({@code PASSENGER}) sea rechazado al
     * intentar actualizar tarifas y que {@code SUPERVISOR} pueda actualizarlas.
     */
    @Test
    public void testRoleAuthorizationOnUpdateFare() {
        assertThrows(
                SecurityException.class,
                () -> proxy.updateFare("T12", 3100.0, RouteCatalogProxy.PASSENGER_ROLE)
        );
        assertEquals(0, realCatalog.getCentralWriteCount());

        String updateResult = proxy.updateFare("T12", 3100.0, RouteCatalogProxy.SUPERVISOR_ROLE);
        assertTrue(updateResult.contains("TARIFA_ACTUALIZADA"));
        assertEquals(1, realCatalog.getCentralWriteCount());

        String afterUpdateRead = proxy.getRouteInfo("T12");
        assertTrue(afterUpdateRead.contains("Tarifa: $3100"));
        assertEquals(2, realCatalog.getCentralReadCount());
    }

    /**
     * Verifica que ruta o rol nulos o vacios (o catalogo real nulo) lancen
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullOrBlankRouteOrRoleThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new RouteCatalogProxy(null));
        assertThrows(IllegalArgumentException.class, () -> proxy.getRouteInfo(""));
        assertThrows(IllegalArgumentException.class, () -> proxy.getRouteInfo("   "));
        assertThrows(IllegalArgumentException.class, () -> proxy.updateFare(null, 3000.0, "SUPERVISOR"));
        assertThrows(IllegalArgumentException.class, () -> proxy.updateFare("T12", 3000.0, ""));
        assertThrows(IllegalArgumentException.class, () -> proxy.updateFare("T12", 3000.0, "   "));
    }
}