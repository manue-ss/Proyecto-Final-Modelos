package co.edu.udistrital.facade;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar el flujo completo de despacho y
 * cierre, la actualizacion de contadores, el bloqueo tras cerrar turno o ante
 * entradas vacias, y el aislamiento de subsistemas en
 * {@link TerminalDispatchFacade}.
 */
public class TerminalDispatchFacadeTest {

    private PlatformControl platformControl;
    private FleetInspection fleetInspection;
    private DispatchLog dispatchLog;
    private ShiftSettlement shiftSettlement;
    private TerminalDispatchFacade facade;

    /**
     * Inicializa los subsistemas y la fachada antes de cada prueba.
     */
    @BeforeEach
    public void setUp() {
        platformControl = new PlatformControl(3);
        fleetInspection = new FleetInspection();
        dispatchLog = new DispatchLog();
        shiftSettlement = new ShiftSettlement();

        fleetInspection.approveUnit("BUS-201");
        fleetInspection.approveUnit("BUS-202");

        facade = new TerminalDispatchFacade(
                platformControl,
                fleetInspection,
                dispatchLog,
                shiftSettlement
        );
    }

    /**
     * Verifica el flujo completo de despacho y cierre, asi como la
     * actualizacion coordinada de contadores en todos los subsistemas.
     */
    @Test
    public void testCompleteDispatchAndCloseShiftUpdatesCounters() {
        String rawReceipt = facade.dispatchService("T12", "BUS-201");

        assertTrue(rawReceipt.contains(TerminalDispatchFacade.FIELD_DELIMITER));
        assertFalse(rawReceipt.contains(System.lineSeparator()));
        assertEquals(2, platformControl.getAvailablePlatforms());
        assertEquals(1, dispatchLog.getTotalDispatches());
        assertEquals(1, shiftSettlement.getDispatchedCount());

        String closeSummary = facade.closeShift();
        assertTrue(shiftSettlement.isShiftClosed());
        assertTrue(closeSummary.contains("Servicios Despachados: 1"));
    }

    /**
     * Verifica que despachar tras cerrar el turno o con codigo de servicio o
     * unidad vacios lance excepcion.
     */
    @Test
    public void testDispatchAfterCloseShiftOrBlankCodeThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> facade.dispatchService("", "BUS-201"));
        assertThrows(IllegalArgumentException.class, () -> facade.dispatchService("   ", "BUS-201"));
        assertThrows(IllegalArgumentException.class, () -> facade.dispatchService("T12", ""));

        facade.closeShift();
        assertThrows(IllegalStateException.class, () -> facade.dispatchService("T12", "BUS-202"));
    }

    /**
     * Verifica que los subsistemas puedan operar de forma aislada y que
     * inyectar dependencias nulas a la fachada lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testSubsystemsIsolationAndNullDependencies() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerminalDispatchFacade(null, fleetInspection, dispatchLog, shiftSettlement)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerminalDispatchFacade(platformControl, null, dispatchLog, shiftSettlement)
        );

        FleetInspection isolatedInspection = new FleetInspection();
        isolatedInspection.approveUnit("BUS-999");
        assertTrue(isolatedInspection.verifyPreTripInspection("BUS-999"));
        assertFalse(isolatedInspection.verifyPreTripInspection("BUS-NO-APROBADO"));
        assertEquals(0, dispatchLog.getTotalDispatches());
    }
}