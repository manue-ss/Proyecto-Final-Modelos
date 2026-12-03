package co.edu.udistrital.visitor;

import co.edu.udistrital.visitor.model.Bus;
import co.edu.udistrital.visitor.model.IVehicleVisitor;
import co.edu.udistrital.visitor.model.Motorcycle;
import co.edu.udistrital.visitor.model.ServiceCenterFleet;
import co.edu.udistrital.visitor.model.ServiceReceipt;
import co.edu.udistrital.visitor.model.Uber;
import co.edu.udistrital.visitor.model.WheelRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de {@link ServiceCenterFleet}: consultas en {@code O(1)},
 * lotes mixtos y extensibilidad OCP al incorporar visitantes nuevos sin
 * modificar vehículos.
 */
public class ServiceCenterFleetTest {

    private WheelRegistry catalog;
    private ServiceCenterFleet fleet;

    @BeforeEach
    public void setUp() {
        catalog = TestFixtures.defaultCatalog();
        fleet = TestFixtures.defaultFleet(catalog);
    }

    @Test
    public void testRegisterAndLookupVehiclesByPlate() {
        fleet.registerBus("bus001", 50.0, 25.0, 1, null, false);
        fleet.registerUber("ubr001", 10.0, 5.0, 1, null, true);

        assertEquals(2, fleet.getVehicleSnapshots().size());
        assertTrue(fleet.existsVehicle("BUS001"));
        assertEquals(
                "BUS001",
                fleet.findVehicleSnapshot("bus001").licensePlate());
    }

    @Test
    public void testMixedBatchExecutionDoesNotAbortOnAlreadyFullVehicle() {
        fleet.registerBus("BUS001", 60.0, 20.0, 2, null, false);
        fleet.registerUber("UBR002", 12.0, 12.0, 0, null, false);
        fleet.registerMotorcycle("MOT003", 4.0, 1.0, 1, null, 200);

        List<ServiceReceipt> receipts =
                fleet.applyVisitorToAll(TestFixtures.defaultGasStation());

        assertEquals(3, receipts.size());
        assertEquals("SERVICED", receipts.get(0).statusCode());
        assertEquals("ALREADY_FULL", receipts.get(1).statusCode());
        assertEquals("SERVICED", receipts.get(2).statusCode());
        assertEquals(
                60.0,
                fleet.findVehicleSnapshot("BUS001").currentFuel(),
                0.0001);
        assertEquals(
                4.0,
                fleet.findVehicleSnapshot("MOT003").currentFuel(),
                0.0001);
    }

    @Test
    public void testDuplicateNonExistentAndEmptyFleetThrowException() {
        fleet.registerMotorcycle("DUP001", 4.0, 1.0, 1, null, 150);

        assertThrows(
                IllegalArgumentException.class,
                () -> fleet.registerUber("DUP001", 12.0, 5.0, 1, null, false));
        assertThrows(
                IllegalArgumentException.class,
                () -> fleet.findVehicleSnapshot("NOEX99"));

        ServiceCenterFleet emptyFleet = TestFixtures.defaultFleet(catalog);
        assertThrows(
                IllegalStateException.class,
                () -> emptyFleet.applyVisitorToAll(
                        TestFixtures.defaultGasStation()));
    }

    @Test
    public void testNewVisitorOperationAddedWithoutModifyingVehicles() {
        IVehicleVisitor inspectionVisitor = new IVehicleVisitor() {
            @Override
            public ServiceReceipt visit(Bus bus) {
                var item = new ServiceReceipt.ReceiptItem(
                        "INSPECTION", "BRAKES", 1.0, 485000.0, 485000.0);
                return new ServiceReceipt(
                        "INSPECTION", "SERVICED", bus.getVehicleType(),
                        bus.getLicensePlate(), List.of(item), 485000.0);
            }

            @Override
            public ServiceReceipt visit(Uber uber) {
                var item = new ServiceReceipt.ReceiptItem(
                        "INSPECTION", "EMISSIONS", 1.0, 298000.0, 298000.0);
                return new ServiceReceipt(
                        "INSPECTION", "SERVICED", uber.getVehicleType(),
                        uber.getLicensePlate(), List.of(item), 298000.0);
            }

            @Override
            public ServiceReceipt visit(Motorcycle motorcycle) {
                var item = new ServiceReceipt.ReceiptItem(
                        "INSPECTION", "LIGHTS", 1.0, 195000.0, 195000.0);
                return new ServiceReceipt(
                        "INSPECTION", "SERVICED", motorcycle.getVehicleType(),
                        motorcycle.getLicensePlate(), List.of(item), 195000.0);
            }
        };

        fleet.registerBus("BUS001", 50.0, 25.0, 0, null, false);
        fleet.registerUber("UBR001", 10.0, 5.0, 0, null, false);
        fleet.registerMotorcycle("MOT001", 3.0, 1.0, 0, null, 200);

        List<ServiceReceipt> receipts =
                fleet.applyVisitorToAll(inspectionVisitor);

        assertEquals(3, receipts.size());
        assertEquals("INSPECTION", receipts.get(0).serviceCode());
        assertEquals(485000.0, receipts.get(0).totalCost(), 0.01);
        assertEquals(298000.0, receipts.get(1).totalCost(), 0.01);
        assertEquals(195000.0, receipts.get(2).totalCost(), 0.01);
    }
}
