package co.edu.udistrital.chainofres.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.udistrital.chainofres.model.ControlCenterHandler;
import co.edu.udistrital.chainofres.model.IncidentHandler;
import co.edu.udistrital.chainofres.model.IncidentResolution;
import co.edu.udistrital.chainofres.model.LineSupervisorHandler;
import co.edu.udistrital.chainofres.model.StationOperatorHandler;
import co.edu.udistrital.chainofres.view.IIncidentOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de caja negra para {@link Client} con doble de salida en memoria.
 */
class ClientControllerTest {

    private InMemoryIncidentOutput outputDouble;
    private Client client;

    /**
     * Configura la cadena de manejo y el controlador antes de cada prueba.
     */
    @BeforeEach
    void setUp() {
        IncidentHandler operator = new StationOperatorHandler();
        operator.setNext(new LineSupervisorHandler())
                .setNext(new ControlCenterHandler());
        outputDouble = new InMemoryIncidentOutput();
        client = new Client(operator, outputDouble);
    }

    /**
     * Verifica el reporte exitoso y el almacenamiento en el historial.
     */
    @Test
    void reportsIncidentAndStoresResolutionInHistory() {
        assertTrue(client.showIncidentHistory().isEmpty());

        Optional<IncidentResolution> result = client.reportIncident(
                "INC-10", "Estación Calle 26", "Demora en despacho", 2);

        assertTrue(result.isPresent());
        assertEquals("Supervisor de Línea", result.get().resolvedBy());
        assertEquals(1, outputDouble.resolutions.size());
        assertEquals(0, outputDouble.errors.size());
        assertEquals(1, client.showIncidentHistory().size());
        assertEquals(2, outputDouble.historySnapshots.size());
    }

    /**
     * Verifica que errores de validación se reporten sin detener el flujo.
     */
    @Test
    void capturesValidationErrorsWithoutStoppingFlow() {
        Optional<IncidentResolution> invalid = client.reportIncident(
                "INC-11", "Portal Tunal", "Severidad inválida", 9);

        assertTrue(invalid.isEmpty());
        assertEquals(1, outputDouble.errors.size());
        assertEquals(0, outputDouble.resolutions.size());
        assertTrue(client.showIncidentHistory().isEmpty());
    }

    /**
     * Verifica que el constructor rechace dependencias nulas.
     */
    @Test
    void rejectsNullDependencies() {
        IncidentHandler handler = new StationOperatorHandler();
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(null, outputDouble));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(handler, null));
    }

    /**
     * Doble de salida en memoria para verificar las llamadas del controlador.
     */
    private static final class InMemoryIncidentOutput
            implements IIncidentOutput {

        private final List<IncidentResolution> resolutions = new ArrayList<>();
        private final List<List<IncidentResolution>> historySnapshots =
                new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override
        public void showResolution(IncidentResolution resolution) {
            resolutions.add(resolution);
        }

        @Override
        public void showHistory(List<IncidentResolution> history) {
            historySnapshots.add(history);
        }

        @Override
        public void showError(String errorMessage) {
            errors.add(errorMessage);
        }
    }
}
