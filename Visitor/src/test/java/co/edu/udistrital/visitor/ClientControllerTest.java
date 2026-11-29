// Archivo: ClientControllerTest.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clase de pruebas unitarias segregada para validar la única fachada pública del módulo
 * (ClientVisitor), la ocultación a nivel de paquete de las clases internas y el retorno
 * de cadenas crudas con delimitador para la futura interfaz gráfica común.
 */
public class ClientControllerTest {

    private final IOFactory ioFactory = new IOFactory();
    private ClientVisitor facade;

    @BeforeEach
    public void setUp() {
        AppConfig.loadDefaultProperties();
        WheelRegistry.loadDefaultRegistry();
        facade = new ClientVisitor(ioFactory.consoleOut());
    }

    @Test
    public void testClientVisitorIsOnlyPublicClassInModule() {
        assertTrue(Modifier.isPublic(ClientVisitor.class.getModifiers()));
        assertFalse(Modifier.isPublic(IVehicle.class.getModifiers()));
        assertFalse(Modifier.isPublic(AbstractVehicle.class.getModifiers()));
        assertFalse(Modifier.isPublic(Bus.class.getModifiers()));
        assertFalse(Modifier.isPublic(Uber.class.getModifiers()));
        assertFalse(Modifier.isPublic(Motorcycle.class.getModifiers()));
        assertFalse(Modifier.isPublic(IVehicleVisitor.class.getModifiers()));
        assertFalse(Modifier.isPublic(GasStationVisitor.class.getModifiers()));
        assertFalse(Modifier.isPublic(MechanicWorkshopVisitor.class.getModifiers()));
        assertFalse(Modifier.isPublic(IServiceCenterFleet.class.getModifiers()));
        assertFalse(Modifier.isPublic(ServiceCenterFleet.class.getModifiers()));
        assertFalse(Modifier.isPublic(AppConfig.class.getModifiers()));
        assertFalse(Modifier.isPublic(WheelSpec.class.getModifiers()));
        assertFalse(Modifier.isPublic(WheelRegistry.class.getModifiers()));
    }

    @Test
    public void testFacadeObjectCreationAndPatternExecutionReturnRawDelimitedStrings() {
        assertFalse(facade.hasRegisteredVehicles());

        String busState = facade.createBus(
                "BUS777",
                60.0,
                20.0,
                2,
                "Rueda Artillera Reforzada (Rin 22.5)"
        );
        String uberState = facade.createVehicle("Uber", "UBR101", 12.0, 4.0, 1, null);

        assertTrue(facade.hasRegisteredVehicles());
        assertTrue(facade.existsVehicleWithPlate("bus777"));
        assertTrue(busState.contains(facade.getLineDelimiter()));
        assertTrue(uberState.contains("Tipo: Uber"));

        String fuelReport = facade.executeGasStation("BUS777");
        String workshopReport = facade.executeWorkshop("BUS777");
        String updatedState = facade.getVehicleState("BUS777");

        assertTrue(fuelReport.contains("40.00 gal"));
        assertTrue(workshopReport.contains("Rueda Artillera Reforzada (Rin 22.5)"));
        assertTrue(updatedState.contains("Combustible: 60.00 / 60.00 gal"));
        assertTrue(updatedState.contains("Ruedas desgastadas: 0 / 6"));
    }

    @Test
    public void testFacadeWheelCatalogRegistrationAndFormattingForGui() {
        String registeredWheelRaw = facade.registerWheelOption(
                "Motorcycle",
                "Rueda Pistera Slick Competicion (Rin 17)",
                390000.0
        );
        List<String> motoWheels = facade.getRegisteredWheelsForType("Motorcycle");

        assertTrue(registeredWheelRaw.contains("Rueda Pistera Slick Competicion (Rin 17)"));
        assertEquals(3, motoWheels.size());

        String formattedForGui = LineBreakFormatter.format(registeredWheelRaw, facade.getLineDelimiter());
        assertTrue(formattedForGui.contains(System.lineSeparator()));
        assertFalse(formattedForGui.contains(facade.getLineDelimiter()));
    }

    @Test
    public void testFacadeNullDependenciesAndUnsupportedTypeThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new ClientVisitor(null));
        assertThrows(IllegalArgumentException.class,
                () -> facade.createVehicle("Avion", "AVN001", 100.0, 50.0, 2, null));
    }
}
