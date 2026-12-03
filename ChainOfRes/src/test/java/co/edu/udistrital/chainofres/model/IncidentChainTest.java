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
 * Pruebas unitarias de la cadena de responsabilidad de incidencias.
 */
class IncidentChainTest {

    private IncidentHandler chain;

    /**
     * Inicializa la cadena completa de tres niveles antes de cada prueba.
     */
    @BeforeEach
    void setUp() {
        IncidentHandler operator = new StationOperatorHandler();
        IncidentHandler supervisor = new LineSupervisorHandler();
        IncidentHandler controlCenter = new ControlCenterHandler();
        operator.setNext(supervisor).setNext(controlCenter);
        this.chain = operator;
    }

    /**
     * Verifica la atención en el primer eslabón para severidad menor.
     */
    @Test
    void handlesMinorIncidentAtFirstLevel() {
        Incident incident = new Incident(
                "INC-01", "Estación Ricaurte", "Torniquete atascado", 1);

        IncidentResolution resolution = chain.handle(incident);

        assertTrue(resolution.resolved());
        assertEquals("Operador de Estación", resolution.resolvedBy());
        assertEquals(
                List.of("Operador de Estación: atendida"),
                resolution.trace());
    }

    /**
     * Verifica el escalamiento al segundo eslabón para severidad media.
     */
    @Test
    void escalatesModerateIncidentToSecondLevel() {
        Incident incident = new Incident(
                "INC-02", "Corredor NQS", "Retraso de flota en pico", 2);

        IncidentResolution resolution = chain.handle(incident);

        assertTrue(resolution.resolved());
        assertEquals("Supervisor de Línea", resolution.resolvedBy());
        assertEquals(
                List.of(
                        "Operador de Estación: escalada",
                        "Supervisor de Línea: atendida"),
                resolution.trace());
    }

    /**
     * Verifica el escalamiento al tercer eslabón para severidad crítica.
     */
    @Test
    void escalatesCriticalIncidentToThirdLevel() {
        Incident incident = new Incident(
                "INC-03", "Troncal Caracas", "Colisión con cierre", 3);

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

    /**
     * Verifica el retorno controlado cuando no existe siguiente eslabón.
     */
    @Test
    void returnsUnresolvedWhenChainHasNoNextHandler() {
        IncidentHandler singleLevelChain = new StationOperatorHandler();
        Incident criticalIncident = new Incident(
                "INC-04", "Portal Américas", "Falla eléctrica mayor", 3);

        IncidentResolution res = singleLevelChain.handle(criticalIncident);

        assertFalse(res.resolved());
        assertNull(res.resolvedBy());
        assertEquals(
                List.of("Operador de Estación: sin siguiente eslabón"),
                res.trace());
    }

    /**
     * Verifica el retorno controlado en cadena parcial multi-eslabón.
     */
    @Test
    void returnsUnresolvedTraceAcrossMultipleHopsWithoutFinalHandler() {
        IncidentHandler partialChain = new StationOperatorHandler();
        partialChain.setNext(new LineSupervisorHandler());
        Incident critical = new Incident(
                "INC-04B", "Portal Américas", "Falla eléctrica mayor", 3);

        IncidentResolution res = partialChain.handle(critical);

        assertFalse(res.resolved());
        assertNull(res.resolvedBy());
        assertEquals(
                List.of(
                        "Operador de Estación: escalada",
                        "Supervisor de Línea: sin siguiente eslabón"),
                res.trace());
    }

    /**
     * Verifica que cada manejador concreto rechace una incidencia nula.
     */
    @Test
    void throwsExceptionWhenIncidentIsNullOnAnyHandler() {
        assertThrows(
                IllegalArgumentException.class,
                () -> chain.handle(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> new LineSupervisorHandler().handle(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> new ControlCenterHandler().handle(null));
    }

    /**
     * Verifica que severidades fuera de rango lancen excepción.
     */
    @Test
    void throwsExceptionWhenSeverityIsOutOfRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Incident("INC-05", "Portal Sur", "Inválido", 0));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Incident("INC-06", "Portal Sur", "Inválido", 4));
    }

    /**
     * Verifica validación de campos vacíos, nulos y auto-enlace en cadena.
     */
    @Test
    void throwsExceptionOnInvalidIncidentFieldsOrSelfLink() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Incident(" ", "Portal Norte", "Descripción", 1));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Incident("INC-07", "", "Descripción", 1));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Incident("INC-08", "Portal Norte", null, 1));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Incident(
                        "INC-09", "Portal Norte", "Descripción", null));

        IncidentHandler operator = new StationOperatorHandler();
        assertThrows(
                IllegalArgumentException.class,
                () -> operator.setNext(operator));
    }
}
