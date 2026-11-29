// Archivo: VehicleModelTest.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clase de pruebas unitarias segregada para validar las entidades de dominio internas
 * (Bus, Uber, Motorcycle), la resolución del tipo vía getClass().getSimpleName(),
 * el registro dinámico WheelRegistry y el método clásico toString() con delimitador.
 */
public class VehicleModelTest {

    @BeforeEach
    public void setUp() {
        AppConfig.loadDefaultProperties();
        WheelRegistry.loadDefaultRegistry();
    }

    @Test
    public void testVehicleTypeResolvedViaGetClassAndWheelsFromProperties() {
        IVehicle bus = new Bus("BUS100", 60.0, 20.0, 2);
        IVehicle uber = new Uber("UBR100", 12.0, 4.0, 1);
        IVehicle moto = new Motorcycle("MOT100", 4.0, 1.0, 1);

        assertEquals("Bus", bus.getVehicleType());
        assertEquals("Uber", uber.getVehicleType());
        assertEquals("Motorcycle", moto.getVehicleType());

        assertEquals(AppConfig.getInt("vehicle.bus.wheels"), bus.getTotalWheels());
        assertEquals(AppConfig.getInt("vehicle.uber.wheels"), uber.getTotalWheels());
        assertEquals(AppConfig.getInt("vehicle.motorcycle.wheels"), moto.getTotalWheels());
    }

    @Test
    public void testClassicToStringUsesConfiguredLineDelimiterAndGenericWheelSpec() {
        String delimiter = AppConfig.getLineDelimiter();
        WheelSpec touringSpec = WheelRegistry.getWheelsForVehicleType("Motorcycle").get(1);
        IVehicle moto = new Motorcycle("MOT777", 4.0, 1.5, 1, touringSpec);

        String rawToString = moto.toString();

        assertTrue(rawToString.contains(delimiter));
        assertFalse(rawToString.contains("\n"));
        assertTrue(rawToString.contains("Tipo: Motorcycle"));
        assertTrue(rawToString.contains("Placa: MOT777"));
        assertTrue(rawToString.contains(touringSpec.getName()));
    }

    @Test
    public void testIncompatibleWheelSpecForVehicleTypeThrowsException() {
        WheelSpec motoWheel = WheelRegistry.getDefaultWheelForVehicleType("Motorcycle");
        WheelSpec busWheel = WheelRegistry.getDefaultWheelForVehicleType("Bus");
        WheelSpec uberWheel = WheelRegistry.getDefaultWheelForVehicleType("Uber");

        assertThrows(IllegalArgumentException.class,
                () -> new Bus("BUS111", 50.0, 10.0, 2, motoWheel));
        assertThrows(IllegalArgumentException.class,
                () -> new Uber("UBR111", 12.0, 5.0, 1, busWheel));
        assertThrows(IllegalArgumentException.class,
                () -> new Motorcycle("MOT111", 4.0, 1.0, 1, uberWheel));
    }

    @Test
    public void testInvalidVehicleInvariantsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new Bus("   ", 50.0, 10.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Uber(null, 12.0, 5.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Motorcycle("MOT111", 0.0, 0.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Bus("BUS111", -20.0, 0.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Uber("UBR111", 12.0, -1.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Uber("UBR111", 12.0, 15.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Bus("BUS111", 50.0, 10.0, 7));
        assertThrows(IllegalArgumentException.class, () -> new Uber("UBR111", 12.0, 5.0, 5));
        assertThrows(IllegalArgumentException.class, () -> new Motorcycle("MOT111", 4.0, 1.0, 3));
        assertThrows(IllegalArgumentException.class, () -> new Motorcycle("MOT111", 4.0, 1.0, -1));
    }
}
