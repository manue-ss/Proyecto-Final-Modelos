package co.edu.udistrital.composite;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar el comportamiento uniforme de hojas
 * y compuestos, el calculo recursivo de aforo y ocupacion, la modificacion de
 * subelementos y las validaciones de error en {@link NetworkElement}.
 */
public class NetworkElementTest {

    /**
     * Verifica que una hoja {@link Platform} retorne su propio aforo, ocupacion
     * y saturacion sin saltos de linea en su salida cruda.
     */
    @Test
    public void testLeafPlatformReturnsOwnValues() {
        Platform platform = new Platform("Anden Norte 1", 100, 25);

        assertEquals(100, platform.getMaxCapacity());
        assertEquals(25, platform.getCurrentOccupancy());
        assertEquals(25.0, platform.getSaturationPercentage(), 0.001);
        assertTrue(platform.toRawString().contains(NetworkElement.FIELD_DELIMITER));
        assertFalse(platform.toRawString().contains(System.lineSeparator()));
    }

    /**
     * Verifica que {@link Station} y {@link Zone} sumen recursivamente aforo y
     * ocupacion, y actualicen los totales al agregar o quitar subelementos.
     */
    @Test
    public void testCompositeRecursiveSumAndAddRemoveUpdatesTotals() {
        Platform p1 = new Platform("P1", 100, 50);
        Platform p2 = new Platform("P2", 100, 50);
        Station station1 = new Station("Estacion 1");
        station1.addChild(p1);
        station1.addChild(p2);

        Platform p3 = new Platform("P3", 200, 100);
        Station station2 = new Station("Estacion 2");
        station2.addChild(p3);

        Zone zone = new Zone("Zona Central");
        zone.addChild(station1);
        zone.addChild(station2);

        assertEquals(400, zone.getMaxCapacity());
        assertEquals(200, zone.getCurrentOccupancy());
        assertEquals(50.0, zone.getSaturationPercentage(), 0.001);

        assertTrue(station1.removeChild(p2));
        assertEquals(300, zone.getMaxCapacity());
        assertEquals(150, zone.getCurrentOccupancy());
        assertEquals(50.0, zone.getSaturationPercentage(), 0.001);
    }

    /**
     * Verifica que agregar {@code null} o exceder la capacidad maxima de un
     * anden lance {@link IllegalArgumentException}.
     */
    @Test
    public void testAddNullOrExceedCapacityThrowsIllegalArgumentException() {
        Station station = new Station("Estacion Prueba");
        Zone zone = new Zone("Zona Prueba");
        Platform platform = new Platform("Anden 1", 50, 40);

        assertThrows(IllegalArgumentException.class, () -> station.addChild(null));
        assertThrows(IllegalArgumentException.class, () -> zone.addChild(null));
        assertThrows(IllegalArgumentException.class, () -> platform.registerPassengers(15));
        assertThrows(IllegalArgumentException.class, () -> new Platform("Anden Invalido", 50, 60));
    }
}