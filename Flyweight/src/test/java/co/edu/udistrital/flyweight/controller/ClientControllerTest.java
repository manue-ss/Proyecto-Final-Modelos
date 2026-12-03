package co.edu.udistrital.flyweight.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.udistrital.flyweight.model.FleetMap;
import co.edu.udistrital.flyweight.model.StopTypeFactory;
import co.edu.udistrital.flyweight.view.ConsoleFleetMapView;
import co.edu.udistrital.io.view.IOut;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de caja negra para el controlador {@link Client}.
 */
class ClientControllerTest {

    private MemoryOut outDouble;
    private Client client;

    /**
     * Inicializa el controlador con un doble de salida en memoria antes de cada prueba.
     */
    @BeforeEach
    void setUp() {
        outDouble = new MemoryOut();
        FleetMap fleetMap = new FleetMap(new StopTypeFactory());
        ConsoleFleetMapView view = new ConsoleFleetMapView(outDouble);
        client = new Client(fleetMap, view);
    }

    /**
     * Verifica que el registro por lote comparta un único tipo y reporte ahorro de memoria.
     */
    @Test
    void registersBatchAndReportsMemorySavingsThroughView() {
        client.registerBatchStops(
                "TRONCAL",
                "Estación Troncal",
                "icon_troncal",
                "Rojo",
                220,
                "EST",
                10,
                1.0,
                2.0,
                0.5,
                0.5);
        client.showUniqueTypes();
        client.showAllStops();
        client.showMemoryReport();

        assertTrue(outDouble.errors.isEmpty());
        assertTrue(outDouble.lines.stream().anyMatch(line ->
                line.contains("Paradas creadas: 10")
                        && line.contains("Instancias únicas StopType: 1")));
    }

    /**
     * Verifica la actualización de coordenadas y la entrega de errores a la vista.
     */
    @Test
    void updatesPositionAndHandlesInvalidInputsGracefully() {
        client.registerStopWithType(
                "BUS-10",
                4.5,
                -74.1,
                "ALIMENTADOR",
                "Bus Alimentador",
                "icon_bus",
                "Verde",
                45);
        client.updateStopPosition("BUS-10", 4.6, -74.2);
        client.registerStopWithExistingType("BUS-11", 4.7, -74.3, "INEXISTENTE");

        assertTrue(outDouble.lines.stream().anyMatch(
                line -> line.contains("BUS-10") && line.contains("4.60")));
        assertEquals(1, outDouble.errors.size());
    }

    /**
     * Doble de salida en memoria que captura mensajes estándar y errores sin usar consola.
     */
    private static final class MemoryOut implements IOut {

        private final List<String> lines = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override
        public void show(String message) {
            lines.add(message);
        }

        @Override
        public void showLine(String message) {
            lines.add(message);
        }

        @Override
        public void showError(String errorMessage) {
            errors.add(errorMessage);
        }
    }
}
