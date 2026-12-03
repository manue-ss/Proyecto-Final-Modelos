package co.edu.udistrital.visitor;

import co.edu.udistrital.visitor.model.Bus;
import co.edu.udistrital.visitor.model.IVehicleVisitor;
import co.edu.udistrital.visitor.model.MechanicWorkshopVisitor;
import co.edu.udistrital.visitor.model.Motorcycle;
import co.edu.udistrital.visitor.model.ServiceReceipt;
import co.edu.udistrital.visitor.model.Uber;
import co.edu.udistrital.visitor.model.Vehicle;
import co.edu.udistrital.visitor.model.WheelRegistry;
import co.edu.udistrital.visitor.model.WheelSpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias del visitante {@link MechanicWorkshopVisitor} y del
 * catálogo {@link WheelRegistry}.
 */
public class MechanicWorkshopVisitorTest {

    private WheelRegistry catalog;
    private IVehicleVisitor workshop;

    @BeforeEach
    public void setUp() {
        catalog = TestFixtures.defaultCatalog();
        workshop = TestFixtures.defaultWorkshop();
    }

    @Test
    public void testWorkshopAppliesTypeSpecificCalibrationForBus() {
        List<WheelSpec> busWheels = catalog.getWheelsForVehicleType("Bus");
        Vehicle standardBus = new Bus(
                "BUS101", 60.0, 30.0, TestFixtures.STANDARD_BUS_WHEELS,
                2, false, busWheels.get(0), TestFixtures.EPSILON);
        Vehicle articulatedBus = new Bus(
                "ART202", 100.0, 50.0, TestFixtures.ARTICULATED_BUS_WHEELS,
                4, true, busWheels.get(1), TestFixtures.EPSILON);

        ServiceReceipt standardReceipt = standardBus.accept(workshop);
        ServiceReceipt articulatedReceipt = articulatedBus.accept(workshop);

        assertEquals(0, standardBus.getWornWheels());
        assertEquals(
                "BUS_STANDARD_CALIBRATION",
                standardReceipt.items().get(1).itemCode());
        assertEquals(
                (2 * busWheels.get(0).unitPrice()) + TestFixtures.BUS_STD_FEE,
                standardReceipt.totalCost(),
                0.01);

        assertEquals(0, articulatedBus.getWornWheels());
        assertEquals(
                "BUS_ARTICULATED_CALIBRATION",
                articulatedReceipt.items().get(1).itemCode());
        assertEquals(
                (4 * busWheels.get(1).unitPrice()) + TestFixtures.BUS_ART_FEE,
                articulatedReceipt.totalCost(),
                0.01);
    }

    @Test
    public void testWorkshopAppliesTypeSpecificAlignmentForUber() {
        WheelSpec allSeasonWheel =
                catalog.getWheelsForVehicleType("Uber").get(1);
        Vehicle urbanUber = new Uber(
                "UBR100", 12.0, 6.0, TestFixtures.UBER_WHEELS,
                2, false, allSeasonWheel, TestFixtures.EPSILON);
        Vehicle hybridUber = new Uber(
                "UBR200", 12.0, 6.0, TestFixtures.UBER_WHEELS,
                2, true, allSeasonWheel, TestFixtures.EPSILON);

        ServiceReceipt urbanReceipt = urbanUber.accept(workshop);
        ServiceReceipt hybridReceipt = hybridUber.accept(workshop);

        assertEquals(
                "UBER_URBAN_ALIGNMENT",
                urbanReceipt.items().get(1).itemCode());
        assertEquals(
                (2 * allSeasonWheel.unitPrice()) + TestFixtures.UBER_URBAN_FEE,
                urbanReceipt.totalCost(),
                0.01);

        assertEquals(
                "UBER_HYBRID_ALIGNMENT",
                hybridReceipt.items().get(1).itemCode());
        assertEquals(
                (2 * allSeasonWheel.unitPrice()) + TestFixtures.UBER_HYBRID_FEE,
                hybridReceipt.totalCost(),
                0.01);
    }

    @Test
    public void testWorkshopAppliesDynamicCatalogWheelForMotorcycle() {
        WheelSpec enduroWheel = catalog.registerWheel(
                "Motorcycle",
                "Rueda Enduro Taco Off-Road (Rin 21)",
                310000.0
        );
        Vehicle urbanMoto = new Motorcycle(
                "MOT125", 3.5, 2.0, TestFixtures.MOTORCYCLE_WHEELS,
                1, 125, enduroWheel, TestFixtures.EPSILON);
        Vehicle sportMoto = new Motorcycle(
                "MOT600", 4.5, 2.0, TestFixtures.MOTORCYCLE_WHEELS,
                2, 600, enduroWheel, TestFixtures.EPSILON);

        ServiceReceipt urbanReceipt = urbanMoto.accept(workshop);
        ServiceReceipt sportReceipt = sportMoto.accept(workshop);

        assertEquals(
                "MOTORCYCLE_CHAIN_ADJUSTMENT",
                urbanReceipt.items().get(1).itemCode());
        assertEquals(
                310000.0 + TestFixtures.MOTO_CHAIN_FEE,
                urbanReceipt.totalCost(),
                0.01);

        assertEquals(
                "MOTORCYCLE_SPORT_BALANCE",
                sportReceipt.items().get(1).itemCode());
        assertEquals(
                (2 * 310000.0) + TestFixtures.MOTO_SPORT_FEE,
                sportReceipt.totalCost(),
                0.01);
    }

    @Test
    public void testZeroWornWheelsReturnsControlledSkippedReceipt() {
        WheelSpec uberWheel = catalog.getDefaultWheelForVehicleType("Uber");
        Vehicle newUber = new Uber(
                "NEW001", 12.0, 6.0, TestFixtures.UBER_WHEELS,
                0, false, uberWheel, TestFixtures.EPSILON);

        ServiceReceipt receipt = newUber.accept(workshop);

        assertEquals("MECHANIC_WORKSHOP", receipt.serviceCode());
        assertEquals("NO_WORN_WHEELS", receipt.statusCode());
        assertTrue(receipt.items().isEmpty());
        assertEquals(0.0, receipt.totalCost(), 0.0001);
        assertThrows(
                IllegalArgumentException.class,
                () -> catalog.registerWheel("Bus", "Llanta Inválida", -100.0));
    }
}
