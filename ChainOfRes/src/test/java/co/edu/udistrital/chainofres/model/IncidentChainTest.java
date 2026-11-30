package co.edu.udistrital.chainofres.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de la cadena de responsabilidad de incidencias operativas.
 */
class IncidentChainTest {

    private IncidentHandler chain;

    @BeforeEach
    void setUp() {
        IncidentHandler operator = new StationOperatorHandler();
        IncidentHandler supervisor = new LineSupervisorHandler();
        IncidentHandler controlCenter = new ControlCenterHandler();
        operator.setNext(supervisor).setNext(controlCenter);
        this.chain = operator;
    }

    @Test
    void handlesMinorIncidentAtFirstLevel() {
        Incident incident = new Incident("INC-01", "Estación Ricaurte", "Torniquete atascado", 1);

        IncidentResolution resolution = chain.handle(incident);

        assertTrue(resolution.resolved());
        assertEquals("Operador de Estación", resolution.resolvedBy());
        assertEquals(List.of("Operador de Estación: atendida"), resolution.trace());
    }

    @Test
    void escalatesModerateIncidentToSecondLevel() {
        Incident incident = new Incident("INC-02", "Corredor NQS", "Retraso de flota en hora pico", 2);

        IncidentResolution resolution = chain.handle(incident);

        assertTrue(resolution.resolved());
        assertEquals("Supervisor de Línea", resolution.resolvedBy());
        assertEquals(
                List.of(
                        "Operador de Estación: escalada",
                        "Supervisor de Línea: atendida"),
                resolution.trace());
    }

    @Test
    void escalatesCriticalIncidentToThirdLevel() {
        Incident incident = new Incident("INC-03", "Troncal Caracas", "Colisión con cierre de carril", 3);

        IncidentResolution resolution = chain.handle(incident);

        assertTrue(resolution.resolved());
        assertEquals("Centro de Control", resolution.resolvedBy());
        assertEquals(
                List.of(
                        "Operador de Estación: escalada",
                        "Supervisor de Línea: escalada",
                        "Centro de Control: atendida"),
                resolution.trace());
    }

    @Test
    void returnsUnresolvedWhenChainHasNoNextHandler() {
        IncidentHandler singleLevelChain = new StationOperatorHandler();
        Incident criticalIncident = new Incident("INC-04", "Portal Américas", "Falla eléctrica mayor", 3);

        IncidentResolution resolution = singleLevelChain.handle(criticalIncident);

        assertFalse(resolution.resolved());
        assertNull(resolution.resolvedBy());
        assertEquals(List.of("Operador de Estación: sin siguiente eslabón"), resolution.trace());
    }

    @Test
    void throwsExceptionWhenIncidentIsNull() {
        assertThrows(IllegalArgumentException.class, () -> chain.handle(null));
    }

    @Test
    void throwsExceptionWhenSeverityIsOutOfRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new Incident("INC-05", "Portal Sur", "Evento inválido", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Incident("INC-06", "Portal Sur", "Evento inválido", 4));
    }

    @Test
    void throwsExceptionOnInvalidIncidentFieldsOrSelfLink() {
        assertThrows(IllegalArgumentException.class,
                () -> new Incident(" ", "Portal Norte", "Descripción", 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Incident("INC-07", "", "Descripción", 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Incident("INC-08", "Portal Norte", null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Incident("INC-09", "Portal Norte", "Descripción", null));

        IncidentHandler operator = new StationOperatorHandler();
        assertThrows(IllegalArgumentException.class, () -> operator.setNext(operator));
    }
}
