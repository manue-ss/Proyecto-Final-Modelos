package co.edu.udistrital.observer;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la integracion de
 * {@link ClientObserver} con {@link LineMonitor} y
 * {@link LineBreakFormatter}.
 */
public class ClientObserverTest {

    /**
     * Verifica que las notificaciones crudas se formateen correctamente con
     * {@link LineBreakFormatter}.
     */
    @Test
    public void testClientObserverFormattingWithLineBreakFormatter() {
        ClientObserver client = new ClientObserver();
        String raw = client.getMonitor().changeStatus("DELAYED");
        String formatted = LineBreakFormatter.format(raw, LineObserver.FIELD_DELIMITER);

        assertFalse(raw.contains(System.lineSeparator()));
        assertTrue(formatted.contains(System.lineSeparator()));
        assertFalse(formatted.contains(LineObserver.FIELD_DELIMITER));
    }

    /**
     * Verifica que construir {@link ClientObserver} con dependencias nulas lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullDependenciesThrowIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ClientObserver(null, new LineMonitor("L1"), new StationBoardObserver("B1"), new DispatchAlertObserver("A1"), new PassengerAppObserver("P1"))
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new ClientObserver(new IOFactory(), null, new StationBoardObserver("B1"), new DispatchAlertObserver("A1"), new PassengerAppObserver("P1"))
        );
    }
}