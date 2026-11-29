// Archivo: MechanicWorkshopVisitorTest.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clase de pruebas unitarias segregada para validar el Taller Mecánico (MechanicWorkshopVisitor)
 * y el registro dinámico de llantas desde JSON (wheels.json) o desde código (WheelRegistry).
 */
public class MechanicWorkshopVisitorTest {

    private MechanicWorkshopVisitor workshop;

    @BeforeEach
    public void setUp() {
        AppConfig.loadDefaultProperties();
        WheelRegistry.loadDefaultRegistry();
        workshop = new MechanicWorkshopVisitor();
    }

    @Test
    public void testWorkshopSellsRegisteredJsonWheelsForBus() {
        List<WheelSpec> busWheels = WheelRegistry.getWheelsForVehicleType("Bus");
        IVehicle radialBus = new Bus("BUS101", 60.0, 30.0, 2, busWheels.get(0));
        IVehicle reinforcedBus = new Bus("BUS202", 60.0, 30.0, 2, busWheels.get(1));

        String radialReport = radialBus.accept(workshop);
        String reinforcedReport = reinforcedBus.accept(workshop);

        assertEquals(0, radialBus.getWornWheels());
        assertEquals(0, reinforcedBus.getWornWheels());
        assertTrue(radialReport.contains(busWheels.get(0).getName()));
        assertTrue(reinforcedReport.contains(busWheels.get(1).getName()));
        assertFalse(radialReport.contains("\n"));
    }

    @Test
    public void testDynamicRegistrationOfNewWheelTypeFromCode() {
        WheelSpec customEnduroWheel = WheelRegistry.registerWheel(
                "Motorcycle",
                "Rueda Enduro Taco Off-Road (Rin 21)",
                310000.0
        );
        IVehicle enduroMoto = new Motorcycle("END999", 4.0, 2.0, 2, customEnduroWheel);

        String report = enduroMoto.accept(workshop);

        assertEquals(0, enduroMoto.getWornWheels());
        assertTrue(report.contains("Rueda Enduro Taco Off-Road (Rin 21)"));
        assertTrue(report.contains("$620000.00"));
    }

    @Test
    public void testWorkshopSellsRegisteredWheelsForUberAndMotorcycle() {
        WheelSpec uberWheel = WheelRegistry.getWheelsForVehicleType("Uber").get(1);
        WheelSpec motoWheel = WheelRegistry.getWheelsForVehicleType("Motorcycle").get(1);

        IVehicle allSeasonUber = new Uber("UBR456", 12.0, 6.0, 4, uberWheel);
        IVehicle touringMoto = new Motorcycle("MOT789", 4.0, 2.0, 2, motoWheel);

        String uberReport = allSeasonUber.accept(workshop);
        String motoReport = touringMoto.accept(workshop);

        assertEquals(0, allSeasonUber.getWornWheels());
        assertEquals(0, touringMoto.getWornWheels());
        assertTrue(uberReport.contains(uberWheel.getName()));
        assertTrue(motoReport.contains(motoWheel.getName()));
    }

    @Test
    public void testWorkshopOnVehicleWithoutWornWheelsThrowsException() {
        IVehicle newUber = new Uber("NEW001", 12.0, 6.0, 0);

        assertThrows(IllegalArgumentException.class, () -> newUber.accept(workshop));
        assertThrows(IllegalArgumentException.class,
                () -> WheelRegistry.registerWheel("Bus", "Llanta Invalida", -100.0));
    }
}
