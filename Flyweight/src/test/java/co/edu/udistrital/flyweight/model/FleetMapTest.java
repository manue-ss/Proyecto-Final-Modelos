package co.edu.udistrital.flyweight.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias para verificar la compartición Flyweight en {@link FleetMap}.
 */
class FleetMapTest {

    private StopTypeFactory factory;
    private FleetMap fleetMap;

    /**
     * Inicializa una fábrica y un mapa de flota limpios antes de cada prueba.
     */
    @BeforeEach
    void setUp() {
        factory = new StopTypeFactory();
        fleetMap = new FleetMap(factory);
    }

    /**
     * Verifica que el conteo de Flyweights únicos sea menor que el total de paradas creadas.
     */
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

    /**
     * Verifica que el estado extrínseco sea independiente y actualizable por parada.
     */
    @Test
    void extrinsicStateRemainsIndependentAndUpdatable() {
        IMapStop first = fleetMap.addStop(
                "BUS-01",
                4.60,
                -74.08,
                "ARTICULADO",
                "Bus Articulado",
                "icon_art",
                "Rojo",
                160);
        IMapStop second = fleetMap.addStopWithExistingType(
                "BUS-02",
                4.65,
                -74.10,
                "ARTICULADO");

        assertSame(first.getStopType(), second.getStopType());
        fleetMap.updateStopPosition("BUS-01", 3.0, 4.0);

        assertEquals(3.0, first.getX());
        assertEquals(4.0, first.getY());
        assertEquals(4.65, second.getX());
        assertEquals(-74.10, second.getY());
        assertEquals(5.0, first.distanceTo(0.0, 0.0), 1e-9);
        assertThrows(IllegalArgumentException.class,
                () -> first.distanceTo(Double.NaN, 0.0));
    }

    /**
     * Verifica que se rechacen códigos duplicados, coordenadas inválidas y tipos huérfanos.
     */
    @Test
    void rejectsDuplicateUnitCodeAndInvalidCoordinatesWithoutOrphaningTypes() {
        fleetMap.addStop("BUS-01", 1.0, 2.0, "ZONAL", "Zonal", "icon_z", "Azul", 45);

        assertThrows(IllegalStateException.class, () ->
                fleetMap.addStopWithExistingType("bus-01", 3.0, 4.0, "ZONAL"));
        assertThrows(IllegalArgumentException.class, () ->
                fleetMap.addStop("BUS-02", Double.NaN, 2.0, "NUEVO", "Bus", "i", "Gris", 30));
        assertFalse(factory.containsType("NUEVO"));
        assertThrows(IllegalArgumentException.class, () ->
                fleetMap.updateStopPosition("BUS-01", Double.NaN, 2.0));
        assertThrows(IllegalArgumentException.class, () ->
                fleetMap.updateStopPosition("NO-EXISTE", 1.0, 2.0));
    }
}
