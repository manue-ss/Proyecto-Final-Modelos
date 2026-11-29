// Archivo: ServiceCenterFleetTest.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clase de pruebas unitarias segregada para validar la estructura de objetos interna
 * (ServiceCenterFleet) y la extensibilidad OCP al agregar nuevas operaciones visitantes.
 */
public class ServiceCenterFleetTest {

    private IServiceCenterFleet fleet;

    @BeforeEach
    public void setUp() {
        AppConfig.loadDefaultProperties();
        WheelRegistry.loadDefaultRegistry();
        fleet = new ServiceCenterFleet();
    }

    @Test
    public void testRegisterAndFindVehiclesByPlate() {
        fleet.registerVehicle(new Bus("BUS001", 50.0, 25.0, 1));
        fleet.registerVehicle(new Uber("UBR001", 10.0, 5.0, 1));

        assertEquals(2, fleet.getVehicles().size());
        assertEquals("BUS001", fleet.findVehicleByPlate("bus001").getLicensePlate());
    }

    @Test
    public void testDuplicateNonExistentAndEmptyFleetThrowException() {
        fleet.registerVehicle(new Motorcycle("DUP001", 4.0, 1.0, 1));

        assertThrows(IllegalArgumentException.class,
                () -> fleet.registerVehicle(new Uber("DUP001", 12.0, 5.0, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> fleet.findVehicleByPlate("NOEX99"));

        IServiceCenterFleet emptyFleet = new ServiceCenterFleet();
        assertThrows(IllegalArgumentException.class,
                () -> emptyFleet.applyVisitorToAll(new GasStationVisitor()));
    }

    @Test
    public void testNewOperationAddedToFleetWithoutModifyingVehicleClasses() {
        String d = AppConfig.getLineDelimiter();
        IVehicleVisitor technicalInspectionVisitor = new IVehicleVisitor() {
            @Override
            public String visit(Bus bus) {
                return "Servicio: Inspección CDA" + d + "Vehículo: Bus (" + bus.getLicensePlate() + ")";
            }

            @Override
            public String visit(Uber uber) {
                return "Servicio: Inspección CDA" + d + "Vehículo: Uber (" + uber.getLicensePlate() + ")";
            }

            @Override
            public String visit(Motorcycle motorcycle) {
                return "Servicio: Inspección CDA" + d + "Vehículo: Motorcycle (" + motorcycle.getLicensePlate() + ")";
            }
        };

        fleet.registerVehicle(new Bus("BUS001", 50.0, 25.0, 0));
        fleet.registerVehicle(new Uber("UBR001", 10.0, 5.0, 0));
        fleet.registerVehicle(new Motorcycle("MOT001", 3.0, 1.0, 0));

        List<String> reports = fleet.applyVisitorToAll(technicalInspectionVisitor);

        assertEquals(3, reports.size());
        assertTrue(reports.get(0).contains("Bus (BUS001)"));
        assertTrue(reports.get(1).contains("Uber (UBR001)"));
        assertTrue(reports.get(2).contains("Motorcycle (MOT001)"));
    }
}
