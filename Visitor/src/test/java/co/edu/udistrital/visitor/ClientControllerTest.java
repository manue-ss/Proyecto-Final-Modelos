package co.edu.udistrital.visitor;

import co.edu.udistrital.visitor.controller.Client;
import co.edu.udistrital.visitor.model.IVehicleVisitor;
import co.edu.udistrital.visitor.model.ServiceCenterFleet;
import co.edu.udistrital.visitor.model.ServiceReceipt;
import co.edu.udistrital.visitor.model.WheelRegistry;
import co.edu.udistrital.visitor.model.WheelSpec;
import co.edu.udistrital.visitor.view.IVisitorView;
import co.edu.udistrital.visitor.view.VisitorConsoleView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de caja negra sobre el controlador {@link Client} utilizando un
 * doble de salida en memoria.
 */
public class ClientControllerTest {

    private InMemoryOut outSpy;
    private ServiceCenterFleet fleet;
    private WheelRegistry catalog;
    private IVehicleVisitor gasStation;
    private IVehicleVisitor workshop;
    private IVisitorView view;
    private Client client;

    @BeforeEach
    public void setUp() {
        catalog = TestFixtures.defaultCatalog();
        fleet = TestFixtures.defaultFleet(catalog);
        gasStation = TestFixtures.defaultGasStation();
        workshop = TestFixtures.defaultWorkshop();
        outSpy = new InMemoryOut();
        view = new VisitorConsoleView(outSpy);
        client = new Client(fleet, catalog, gasStation, workshop, view);
    }

    @Test
    public void testClientBlackBoxHappyPathsAndBatchExecution() {
        assertFalse(client.hasRegisteredVehicles());

        assertTrue(client.registerBus(
                "BUS777", 60.0, 20.0, 2,
                "Rueda Artillera Reforzada (Rin 22.5)", false));
        assertTrue(client.registerUber(
                "UBR101", 12.0, 4.0, 1, null, true));
        assertTrue(client.registerMotorcycle(
                "MOT303", 4.0, 1.5, 1, null, 300));

        assertTrue(client.hasRegisteredVehicles());
        assertTrue(client.existsVehicle("bus777"));

        assertTrue(client.serviceVehicleAtGasStation("BUS777"));
        assertTrue(client.serviceVehicleAtWorkshop("BUS777"));
        assertTrue(client.serviceFleetAtGasStation());
        assertTrue(client.serviceFleetAtWorkshop());
        assertTrue(client.displayFleet());

        String output = outSpy.joinedLines();
        assertTrue(output.contains("BUS777"));
        assertTrue(output.contains("Rueda Artillera Reforzada (Rin 22.5)"));
        assertTrue(output.contains("60.00 / 60.00 gal"));
        assertTrue(outSpy.getErrors().isEmpty());
    }

    @Test
    public void testClientWheelCatalogRegistrationAndListing() {
        assertTrue(client.registerWheelOption(
                "Motorcycle",
                "Rueda Pistera Slick Competicion (Rin 17)",
                390000.0));
        assertTrue(client.displayWheelOptions("MOTORCYCLE"));

        List<String> names = client.listWheelNames("motorcycle");
        assertEquals(3, names.size());
        assertTrue(names.contains("Rueda Pistera Slick Competicion (Rin 17)"));
        assertTrue(outSpy.joinedLines().contains("390,000.00"));
    }

    @Test
    public void testClientHandlesErrorsViaViewWithoutThrowing() {
        assertFalse(client.serviceVehicleAtGasStation("NOEX99"));
        assertFalse(client.registerBus("   ", 50.0, 10.0, 1, null, false));
        assertFalse(client.registerWheelOption("Bus", "Llanta", -100.0));
        assertTrue(client.listWheelNames("Avion").isEmpty());

        assertEquals(4, outSpy.getErrors().size());
    }

    @Test
    public void testConfigLoaderReadsSubpackageResourcesAndRejectsInvalid() {
        ConfigLoader loader = new ConfigLoader();
        Properties properties = loader.loadProperties();
        List<WheelSpec> loadedWheels = loader.loadWheelSpecs();
        WheelRegistry registry = new WheelRegistry(loadedWheels);
        var loadedFleet = loader.createFleet(properties, registry);

        assertFalse(loadedFleet.existsVehicle("NONE"));
        assertEquals(6, loadedWheels.size());

        ConfigLoader missingLoader = new ConfigLoader(
                () -> null,
                () -> new ByteArrayInputStream(
                        "# comentario\n".getBytes(StandardCharsets.UTF_8)));
        assertThrows(
                IllegalStateException.class, missingLoader::loadProperties);
        assertThrows(
                IllegalStateException.class, missingLoader::loadWheelSpecs);

        ConfigLoader malformedCsvLoader = new ConfigLoader(
                () -> null,
                () -> new ByteArrayInputStream(
                        "Bus;SinPrecio".getBytes(StandardCharsets.UTF_8)));
        assertThrows(
                IllegalStateException.class,
                malformedCsvLoader::loadWheelSpecs);
    }

    @Test
    public void testViewRendersCustomReceiptUniformly() {
        var item = new ServiceReceipt.ReceiptItem(
                "INSPECTION", "BRAKES", 1.0, 485000.0, 485000.0);
        view.showServiceReceipt(new ServiceReceipt(
                "INSPECTION", "SERVICED", "Bus",
                "BUS001", List.of(item), 485000.0));
        String output = outSpy.joinedLines();
        assertTrue(output.contains("INSPECTION"));
        assertTrue(output.contains("BRAKES"));
        assertFalse(output.contains("Pieza vendida"));
    }

    @Test
    public void testClientRejectsNullDependencies() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(null, catalog, gasStation, workshop, view));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(fleet, null, gasStation, workshop, view));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(fleet, catalog, null, workshop, view));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(fleet, catalog, gasStation, null, view));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(fleet, catalog, gasStation, workshop, null));
    }
}
