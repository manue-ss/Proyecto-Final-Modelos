package co.edu.udistrital.observer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar notificacion a suscritos,
 * desuscripcion en caliente, consistencia en cambios consecutivos, errores
 * con observador nulo o estado vacio y extensibilidad OCP con un observador
 * stub.
 */
public class LineObserverTest {

    private LineMonitor monitor;
    private StationBoardObserver board;
    private DispatchAlertObserver alert;
    private PassengerAppObserver app;

    /**
     * Inicializa el monitor y los observadores antes de cada prueba.
     */
    @BeforeEach
    public void setUp() {
        monitor = new LineMonitor("LINEA-A");
        board = new StationBoardObserver("Tablero Central");
        alert = new DispatchAlertObserver("Alerta Operativa");
        app = new PassengerAppObserver("App Movil");

        monitor.subscribe(board);
        monitor.subscribe(alert);
        monitor.subscribe(app);
    }

    /**
     * Verifica que todos los observadores suscritos reciban el nuevo estado.
     */
    @Test
    public void testAllSubscribedObserversReceiveStatusChange() {
        String raw = monitor.changeStatus("DELAYED");

        assertEquals("DELAYED", monitor.getCurrentStatus());
        assertEquals("DELAYED", board.getLastStatus());
        assertEquals("DELAYED", alert.getLastStatus());
        assertEquals("DELAYED", app.getLastStatus());
        assertTrue(raw.contains(LineObserver.FIELD_DELIMITER));
        assertFalse(raw.contains(System.lineSeparator()));
    }

    /**
     * Verifica que desuscribir un observador detenga notificaciones
     * posteriores hacia ese canal.
     */
    @Test
    public void testUnsubscribeStopsSubsequentNotifications() {
        monitor.changeStatus("DELAYED");
        assertEquals(1, alert.getNotificationCount());

        assertTrue(monitor.unsubscribe(alert));
        monitor.changeStatus("SUSPENDED");

        assertEquals("SUSPENDED", board.getLastStatus());
        assertEquals("SUSPENDED", app.getLastStatus());
        assertEquals("DELAYED", alert.getLastStatus());
        assertEquals(1, alert.getNotificationCount());
    }

    /**
     * Verifica la consistencia del estado en cambios consecutivos de estado.
     */
    @Test
    public void testConsecutiveStatusChangesMaintainConsistency() {
        monitor.changeStatus("DELAYED");
        monitor.changeStatus("SUSPENDED");
        monitor.changeStatus("NORMAL");

        assertEquals("NORMAL", monitor.getCurrentStatus());
        assertEquals("NORMAL", board.getLastStatus());
        assertEquals(3, board.getNotificationCount());
        assertEquals(3, app.getNotificationCount());
    }

    /**
     * Verifica que pasar observador nulo o estado nulo/vacio lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullObserverOrBlankStatusThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> monitor.subscribe(null));
        assertThrows(IllegalArgumentException.class, () -> monitor.unsubscribe(null));
        assertThrows(IllegalArgumentException.class, () -> monitor.changeStatus(""));
        assertThrows(IllegalArgumentException.class, () -> monitor.changeStatus("   "));
        assertThrows(IllegalArgumentException.class, () -> monitor.changeStatus(null));
    }

    /**
     * Verifica el Principio Abierto/Cerrado (OCP) suscribiendo un observador
     * stub sin modificar {@link LineMonitor}.
     */
    @Test
    public void testOpenClosedPrincipleWithStubObserver() {
        class TelemetryStubObserver implements LineObserver {

            private String receivedLine;
            private String receivedStatus;
            private int calls;

            @Override
            public void onLineStatusChanged(String lineCode, String newStatus) {
                this.receivedLine = lineCode;
                this.receivedStatus = newStatus;
                this.calls++;
            }

            @Override
            public String getObserverName() {
                return "TelemetryStub";
            }

            @Override
            public String getLastNotificationRaw() {
                return "Canal: " + getObserverName() + "|Linea: " + receivedLine + "|Estado: " + receivedStatus;
            }
        }

        TelemetryStubObserver stub = new TelemetryStubObserver();
        monitor.subscribe(stub);
        monitor.changeStatus("SUSPENDED");

        assertEquals(1, stub.calls);
        assertEquals("LINEA-A", stub.receivedLine);
        assertEquals("SUSPENDED", stub.receivedStatus);
    }
}