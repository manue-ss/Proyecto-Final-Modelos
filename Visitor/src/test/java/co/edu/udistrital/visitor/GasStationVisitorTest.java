package co.edu.udistrital.visitor;

import co.edu.udistrital.visitor.model.Bus;
import co.edu.udistrital.visitor.model.GasStationVisitor;
import co.edu.udistrital.visitor.model.IVehicleVisitor;
import co.edu.udistrital.visitor.model.Motorcycle;
import co.edu.udistrital.visitor.model.ServiceReceipt;
import co.edu.udistrital.visitor.model.Uber;
import co.edu.udistrital.visitor.model.Vehicle;
import co.edu.udistrital.visitor.model.WheelRegistry;
import co.edu.udistrital.visitor.model.WheelSpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias del visitante {@link GasStationVisitor} sobre todas las
 * variantes de vehículo.
 */
public class GasStationVisitorTest {

    private WheelRegistry catalog;
    private IVehicleVisitor gasStation;

    @BeforeEach
    public void setUp() {
        catalog = TestFixtures.defaultCatalog();
        gasStation = TestFixtures.defaultGasStation();
    }

    @Test
    public void testGasStationDifferentiatesStandardAndArticulatedBus() {
        WheelSpec busWheel = catalog.getDefaultWheelForVehicleType("Bus");
        Vehicle standardBus = new Bus(
                "BUS123", 60.0, 20.0, TestFixtures.STANDARD_BUS_WHEELS,
                2, false, busWheel, TestFixtures.EPSILON);
        Vehicle articulatedBus = new Bus(
                "ART900", 100.0, 50.0, TestFixtures.ARTICULATED_BUS_WHEELS,
                4, true, busWheel, TestFixtures.EPSILON);

        ServiceReceipt standardReceipt = standardBus.accept(gasStation);
        ServiceReceipt articulatedReceipt = articulatedBus.accept(gasStation);

        assertEquals("DIESEL_B10", standardReceipt.items().get(0).itemCode());
        assertEquals(
                40.0 * TestFixtures.DIESEL_PRICE,
                standardReceipt.totalCost(),
                0.01);

        assertEquals(
                "DIESEL_EURO_VI",
                articulatedReceipt.items().get(0).itemCode());
        assertEquals(
                50.0 * TestFixtures.EURO_DIESEL_PRICE,
                articulatedReceipt.totalCost(),
                0.01);
        assertEquals(100.0, articulatedBus.getCurrentFuel(), 0.0001);
    }

    @Test
    public void testGasStationDifferentiatesConventionalAndHybridUber() {
        WheelSpec uberWheel = catalog.getDefaultWheelForVehicleType("Uber");
        Vehicle conventionalUber = new Uber(
                "UBR101", 12.0, 4.0, TestFixtures.UBER_WHEELS,
                1, false, uberWheel, TestFixtures.EPSILON);
        Vehicle hybridUber = new Uber(
                "UBR202", 12.0, 4.0, TestFixtures.UBER_WHEELS,
                1, true, uberWheel, TestFixtures.EPSILON);

        ServiceReceipt conventionalReceipt =
                conventionalUber.accept(gasStation);
        ServiceReceipt hybridReceipt = hybridUber.accept(gasStation);

        assertEquals(
                "REGULAR_GASOLINE",
                conventionalReceipt.items().get(0).itemCode());
        assertEquals(
                8.0 * TestFixtures.REGULAR_GASOLINE_PRICE,
                conventionalReceipt.totalCost(),
                0.01);

        assertEquals(
                "EXTRA_GASOLINE",
                hybridReceipt.items().get(0).itemCode());
        assertEquals(
                8.0 * TestFixtures.EXTRA_GASOLINE_PRICE,
                hybridReceipt.totalCost(),
                0.01);
    }

    @Test
    public void testGasStationDifferentiatesMotorcycleByDisplacement() {
        WheelSpec motoWheel =
                catalog.getDefaultWheelForVehicleType("Motorcycle");
        Vehicle urbanMoto = new Motorcycle(
                "MOT125", 3.5, 1.5, TestFixtures.MOTORCYCLE_WHEELS,
                1, 125, motoWheel, TestFixtures.EPSILON);
        Vehicle sportMoto = new Motorcycle(
                "MOT321", 4.0, 1.5, TestFixtures.MOTORCYCLE_WHEELS,
                1, 321, motoWheel, TestFixtures.EPSILON);

        ServiceReceipt urbanReceipt = urbanMoto.accept(gasStation);
        ServiceReceipt sportReceipt = sportMoto.accept(gasStation);

        assertEquals(
                "REGULAR_GASOLINE",
                urbanReceipt.items().get(0).itemCode());
        assertEquals(
                2.0 * TestFixtures.REGULAR_GASOLINE_PRICE,
                urbanReceipt.totalCost(),
                0.01);

        assertEquals(
                "EXTRA_GASOLINE",
                sportReceipt.items().get(0).itemCode());
        assertEquals(
                2.5 * TestFixtures.EXTRA_GASOLINE_PRICE,
                sportReceipt.totalCost(),
                0.01);
    }

    @Test
    public void testFullTankReturnsControlledSkippedReceiptWithoutThrowing() {
        WheelSpec busWheel = catalog.getDefaultWheelForVehicleType("Bus");
        Vehicle fullBus = new Bus(
                "FULL01", 50.0, 50.0, TestFixtures.STANDARD_BUS_WHEELS,
                1, false, busWheel, TestFixtures.EPSILON);

        ServiceReceipt receipt = fullBus.accept(gasStation);

        assertEquals("GAS_STATION", receipt.serviceCode());
        assertEquals("ALREADY_FULL", receipt.statusCode());
        assertTrue(receipt.items().isEmpty());
        assertEquals(0.0, receipt.totalCost(), 0.0001);
    }

    @Test
    public void testNullVisitorOrInvalidPriceThrowsException() {
        WheelSpec motoWheel =
                catalog.getDefaultWheelForVehicleType("Motorcycle");
        Vehicle moto = new Motorcycle(
                "MOT001", 3.5, 1.0, TestFixtures.MOTORCYCLE_WHEELS,
                1, 150, motoWheel, TestFixtures.EPSILON);

        assertThrows(
                IllegalArgumentException.class,
                () -> new GasStationVisitor(-1.0, 1.0, 1.0, 1.0, 250));
        assertThrows(
                IllegalArgumentException.class,
                () -> moto.accept(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> gasStation.visit((Bus) null));
    }
}
