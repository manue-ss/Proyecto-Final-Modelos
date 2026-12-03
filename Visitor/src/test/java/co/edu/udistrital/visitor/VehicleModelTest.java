package co.edu.udistrital.visitor;

import co.edu.udistrital.visitor.model.Bus;
import co.edu.udistrital.visitor.model.Motorcycle;
import co.edu.udistrital.visitor.model.Uber;
import co.edu.udistrital.visitor.model.Vehicle;
import co.edu.udistrital.visitor.model.VehicleSnapshot;
import co.edu.udistrital.visitor.model.WheelRegistry;
import co.edu.udistrital.visitor.model.WheelSpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de las entidades del dominio, invariantes numéricas y
 * compatibilidad de llantas.
 */
public class VehicleModelTest {

    private WheelRegistry catalog;

    @BeforeEach
    public void setUp() {
        catalog = TestFixtures.defaultCatalog();
    }

    @Test
    public void testVehicleVariantsAndSnapshotState() {
        WheelSpec busWheel = catalog.getDefaultWheelForVehicleType("Bus");
        WheelSpec uberWheel = catalog.getDefaultWheelForVehicleType("Uber");
        WheelSpec motoWheel =
                catalog.getWheelsForVehicleType("Motorcycle").get(1);

        Vehicle standardBus = new Bus(
                "bus100", 60.0, 20.0, TestFixtures.STANDARD_BUS_WHEELS,
                2, false, busWheel, TestFixtures.EPSILON);
        Vehicle articulatedBus = new Bus(
                "art900", 100.0, 40.0, TestFixtures.ARTICULATED_BUS_WHEELS,
                4, true, busWheel, TestFixtures.EPSILON);
        Vehicle hybridUber = new Uber(
                "ubr100", 12.0, 4.0, TestFixtures.UBER_WHEELS,
                1, true, uberWheel, TestFixtures.EPSILON);
        Vehicle moto = new Motorcycle(
                "mot100", 4.0, 1.0, TestFixtures.MOTORCYCLE_WHEELS,
                1, 321, motoWheel, TestFixtures.EPSILON);

        assertEquals(6, standardBus.getTotalWheels());
        assertEquals(10, articulatedBus.getTotalWheels());
        assertEquals(4, hybridUber.getTotalWheels());
        assertEquals(2, moto.getTotalWheels());

        VehicleSnapshot busSnapshot = articulatedBus.toSnapshot();
        assertEquals("Bus", busSnapshot.vehicleType());
        assertEquals("ART900", busSnapshot.licensePlate());
        assertTrue(busSnapshot.specialVariant());

        VehicleSnapshot motoSnapshot = moto.toSnapshot();
        assertEquals("Motorcycle", motoSnapshot.vehicleType());
        assertEquals(321, motoSnapshot.displacementCc());
        assertFalse(motoSnapshot.specialVariant());
    }

    @Test
    public void testPlateNormalizationUsesLocaleRoot() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            WheelSpec uberWheel = catalog.getDefaultWheelForVehicleType("Uber");
            Vehicle uber = new Uber(
                    "ibi123", 12.0, 4.0, TestFixtures.UBER_WHEELS,
                    1, false, uberWheel, TestFixtures.EPSILON);
            assertEquals("IBI123", uber.getLicensePlate());
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void testIncompatibleWheelSpecThrowsException() {
        WheelSpec motoWheel =
                catalog.getDefaultWheelForVehicleType("Motorcycle");
        WheelSpec busWheel = catalog.getDefaultWheelForVehicleType("Bus");
        WheelSpec uberWheel = catalog.getDefaultWheelForVehicleType("Uber");

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bus(
                        "BUS111", 50.0, 10.0, 6, 2, false,
                        motoWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Uber(
                        "UBR111", 12.0, 5.0, 4, 1, false,
                        busWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Motorcycle(
                        "MOT111", 4.0, 1.0, 2, 1, 200,
                        uberWheel, TestFixtures.EPSILON));
    }

    @Test
    public void testInvalidAndNonFiniteInvariantsThrowException() {
        WheelSpec busWheel = catalog.getDefaultWheelForVehicleType("Bus");
        WheelSpec uberWheel = catalog.getDefaultWheelForVehicleType("Uber");
        WheelSpec motoWheel =
                catalog.getDefaultWheelForVehicleType("Motorcycle");

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bus(
                        "   ", 50.0, 10.0, 6, 1, false,
                        busWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Uber(
                        null, 12.0, 5.0, 4, 1, false,
                        uberWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bus(
                        "BUS111", Double.NaN, 10.0, 6, 1, false,
                        busWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bus(
                        "BUS111", Double.POSITIVE_INFINITY, 10.0, 6, 1, false,
                        busWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Uber(
                        "UBR111", 12.0, Double.NaN, 4, 1, false,
                        uberWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Uber(
                        "UBR111", 12.0, 15.0, 4, 1, false,
                        uberWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bus(
                        "BUS111", 50.0, 10.0, 6, 7, false,
                        busWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bus(
                        "BUS111", 50.0, 10.0, 0, 0, false,
                        busWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bus(
                        "BUS111", 50.0, 10.0, 6, 1, false,
                        busWheel, Double.NaN));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Motorcycle(
                        "MOT111", 4.0, 1.0, 2, 1, 0,
                        motoWheel, TestFixtures.EPSILON));
        assertThrows(
                IllegalArgumentException.class,
                () -> new WheelSpec("Bus", "Test", Double.NaN));
    }
}
