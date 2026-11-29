// Archivo: GasStationVisitorTest.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clase de pruebas unitarias segregada para validar la operación interna
 * de la Estación de Servicio (GasStationVisitor).
 */
public class GasStationVisitorTest {

    private IVehicleVisitor gasStation;

    @BeforeEach
    public void setUp() {
        AppConfig.loadDefaultProperties();
        WheelRegistry.loadDefaultRegistry();
        gasStation = new GasStationVisitor(10000.0, 15000.0, 20000.0);
    }

    @Test
    public void testGasStationSuppliesDieselToBus() {
        IVehicle bus = new Bus("BUS123", 60.0, 20.0, 2);

        String rawReport = bus.accept(gasStation);

        assertEquals(60.0, bus.getCurrentFuel(), 0.0001);
        assertEquals(0.0, bus.getMissingFuel(), 0.0001);
        assertTrue(rawReport.contains(AppConfig.getString("fuel.bus.specification")));
        assertTrue(rawReport.contains("$400000.00"));
        assertTrue(rawReport.contains(AppConfig.getLineDelimiter()));
        assertFalse(rawReport.contains("\n"));
    }

    @Test
    public void testGasStationSuppliesGasolineToUber() {
        IVehicle uber = new Uber("UBR456", 12.0, 4.0, 1);

        String rawReport = uber.accept(gasStation);

        assertEquals(12.0, uber.getCurrentFuel(), 0.0001);
        assertTrue(rawReport.contains(AppConfig.getString("fuel.uber.specification")));
        assertTrue(rawReport.contains("$120000.00"));
    }

    @Test
    public void testGasStationSuppliesSpecificFuelToMotorcycle() {
        IVehicle moto = new Motorcycle("MOT789", 4.0, 1.5, 1);

        String rawReport = moto.accept(gasStation);

        assertEquals(4.0, moto.getCurrentFuel(), 0.0001);
        assertTrue(rawReport.contains(AppConfig.getString("fuel.motorcycle.specification")));
        assertTrue(rawReport.contains("$50000.00"));
    }

    @Test
    public void testBoundaryMinimalFuelFractionAndEmptyTank() {
        IVehicle emptyBus = new Bus("BUS000", 80.0, 0.0, 1);
        IVehicle almostFullMoto = new Motorcycle("MIN001", 3.0, 2.95, 0);

        String busReport = emptyBus.accept(gasStation);
        String motoReport = almostFullMoto.accept(gasStation);

        assertEquals(80.0, emptyBus.getCurrentFuel(), 0.0001);
        assertTrue(busReport.contains("80.00 gal"));
        assertEquals(3.0, almostFullMoto.getCurrentFuel(), 0.0001);
        assertTrue(motoReport.contains("0.05 gal"));
    }

    @Test
    public void testRefuelAlreadyFullTankAndInvalidPricesThrowException() {
        IVehicle fullBus = new Bus("FULL01", 50.0, 50.0, 1);

        assertThrows(IllegalArgumentException.class, () -> fullBus.accept(gasStation));
        assertThrows(IllegalArgumentException.class, () -> new GasStationVisitor(0.0, 15000.0, 20000.0));
        assertThrows(IllegalArgumentException.class, () -> new GasStationVisitor(10000.0, -5.0, 20000.0));
    }
}
