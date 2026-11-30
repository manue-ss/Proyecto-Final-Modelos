package co.edu.udistrital.flyweight.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FleetMapTest {

    private FleetMap fleetMap;

    @BeforeEach
    void setUp() {
        fleetMap = new FleetMap(new StopTypeFactory());
    }

    @Test
    void uniqueFlyweightCountIsLessThanTotalCreatedStops() {
        for (int i = 1; i <= 50; i++) {
            fleetMap.addStop(
                    "EST-" + i,
                    i * 10.0,
                    i * 5.0,
                    "PARADA_TRONCAL",
                    "Estación Troncal",
                    "icon_station",
                    "Rojo",
                    300);
        }
        for (int i = 1; i <= 50; i++) {
            fleetMap.addStop(
                    "BUS-" + i,
                    i * 2.0,
                    i * 3.0,
                    "BUS_ALIMENTADOR",
                    "Bus Alimentador",
                    "icon_bus",
                    "Verde",
                    50);
        }

        MemoryStats stats = fleetMap.getMemoryStats();
        assertEquals(100, stats.totalStops());
        assertEquals(2, stats.uniqueTypes());
        assertEquals(98, stats.reusedReferences());
        assertTrue(stats.uniqueTypes() < stats.totalStops());
        assertSame(
                fleetMap.getStops().get(0).getStopType(),
                fleetMap.getStops().get(49).getStopType());
    }

    @Test
    void extrinsicStateRemainsIndependentAndUpdatable() {
        MapStop first = fleetMap.addStop(
                "BUS-01",
                4.60,
                -74.08,
                "ARTICULADO",
                "Bus Articulado",
                "icon_art",
                "Rojo",
                160);
        MapStop second = fleetMap.addStopWithExistingType("BUS-02", 4.65, -74.10, "ARTICULADO");

        assertSame(first.getStopType(), second.getStopType());
        fleetMap.updateStopPosition("BUS-01", 4.70, -74.05);

        assertEquals(4.70, first.getX());
        assertEquals(-74.05, first.getY());
        assertEquals(4.65, second.getX());
        assertEquals(-74.10, second.getY());
    }

    @Test
    void rejectsDuplicateUnitCodeAndInvalidCoordinates() {
        fleetMap.addStop("BUS-01", 1.0, 2.0, "ZONAL", "Zonal", "icon_z", "Azul", 45);

        assertThrows(IllegalStateException.class, () ->
                fleetMap.addStopWithExistingType("bus-01", 3.0, 4.0, "ZONAL"));
        assertThrows(IllegalArgumentException.class, () ->
                fleetMap.updateStopPosition("BUS-01", Double.NaN, 2.0));
        assertThrows(IllegalArgumentException.class, () ->
                fleetMap.updateStopPosition("NO-EXISTE", 1.0, 2.0));
    }
}
