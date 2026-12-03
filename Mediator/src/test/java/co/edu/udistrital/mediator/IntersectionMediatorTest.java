package co.edu.udistrital.mediator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar que conceder paso bloquea accesos
 * incompatibles, el cambio de prioridad libera el cruce previo, no existen
 * referencias directas entre colegas y se rechazan participantes no
 * registrados o vacios.
 */
public class IntersectionMediatorTest {

    private IntersectionCoordinator coordinator;
    private BrtsCorridor brt;
    private TramCrossing tram;
    private PedestrianCrosswalk pedestrian;

    /**
     * Configura el mediador y registra los tres participantes antes de cada
     * prueba.
     */
    @BeforeEach
    public void setUp() {
        coordinator = new IntersectionCoordinator();
        brt = new BrtsCorridor("BRT");
        tram = new TramCrossing("TRANVIA");
        pedestrian = new PedestrianCrosswalk("PEATON");

        coordinator.registerParticipant(brt);
        coordinator.registerParticipant(tram);
        coordinator.registerParticipant(pedestrian);
    }

    /**
     * Verifica que conceder paso a un participante lo ponga en verde y bloquee
     * en rojo los accesos incompatibles.
     */
    @Test
    public void testGrantingGreenBlocksConflictingAccesses() {
        String raw = coordinator.requestGreenPass("BRT");

        assertTrue(brt.hasGreenLight());
        assertEquals("VERDE", brt.getSignalState());
        assertFalse(tram.hasGreenLight());
        assertEquals("ROJO", tram.getSignalState());
        assertFalse(pedestrian.hasGreenLight());
        assertEquals("ROJO", pedestrian.getSignalState());
        assertEquals("BRT", coordinator.getActiveGreenParticipantId());
        assertTrue(raw.contains(IntersectionMediator.FIELD_DELIMITER));
        assertFalse(raw.contains(System.lineSeparator()));
    }

    /**
     * Verifica que cambiar la prioridad a otro participante libere el cruce
     * previo y le asigne verde al nuevo solicitante.
     */
    @Test
    public void testPriorityChangeReleasesPreviousCrossing() {
        coordinator.requestGreenPass("BRT");
        assertTrue(brt.hasGreenLight());

        coordinator.requestGreenPass("TRANVIA");
        assertFalse(brt.hasGreenLight());
        assertEquals("ROJO", brt.getSignalState());
        assertTrue(tram.hasGreenLight());
        assertEquals("VERDE", tram.getSignalState());
        assertFalse(pedestrian.hasGreenLight());
        assertEquals("TRANVIA", coordinator.getActiveGreenParticipantId());
    }

    /**
     * Verifica que los participantes no mantienen referencias directas entre
     * colegas sino unicamente hacia el mediador.
     */
    @Test
    public void testParticipantsHaveNoDirectPeerReferences() {
        assertEquals(coordinator, brt.getMediator());
        assertEquals(coordinator, tram.getMediator());
        assertEquals(coordinator, pedestrian.getMediator());

        TrafficParticipant unlinked = new PedestrianCrosswalk("PEATON-2");
        assertNull(unlinked.getMediator());
        assertThrows(IllegalStateException.class, unlinked::requestPass);
    }

    /**
     * Verifica que solicitar paso con identificador vacio, nulo o no
     * registrado lance {@link IllegalArgumentException}.
     */
    @Test
    public void testUnregisteredOrBlankParticipantThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> coordinator.requestGreenPass(""));
        assertThrows(IllegalArgumentException.class, () -> coordinator.requestGreenPass("   "));
        assertThrows(IllegalArgumentException.class, () -> coordinator.requestGreenPass(null));
        assertThrows(IllegalArgumentException.class, () -> coordinator.requestGreenPass("NO_EXISTE"));
    }
}