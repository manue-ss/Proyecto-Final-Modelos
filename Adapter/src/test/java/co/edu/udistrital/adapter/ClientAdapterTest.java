package co.edu.udistrital.adapter;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar el intercambio de recolectores en
 * {@link ClientAdapter}, el formateo con {@link LineBreakFormatter} y el
 * rechazo de entradas inválidas.
 */
public class ClientAdapterTest {

    /**
     * Verifica que {@link ClientAdapter#processFare} opere de forma transparente
     * con distintos {@link FareCollector} y formatee con
     * {@link LineBreakFormatter}.
     */
    @Test
    public void testProcessFareWithInterchangeableCollectorsAndFormatter() {
        ClientAdapter client = new ClientAdapter(new IOFactory());

        FareCollector qrAdapter = new QrTransitAdapter(new ExternalQrTransitApi());
        FareCollector cardAdapter = new LegacyCardAdapter(new LegacyContactCardValidator());

        String rawQr = client.processFare(qrAdapter, "QR-ABC", 2950.0);
        String rawCard = client.processFare(cardAdapter, "TULLAVE-123", 2950.0);
        String formattedQr = LineBreakFormatter.format(rawQr, FareCollector.FIELD_DELIMITER);

        assertTrue(rawQr.contains("Validador QR Alimentador"));
        assertTrue(rawCard.contains("Lectora Legada de Contacto"));
        assertTrue(formattedQr.contains(System.lineSeparator()));
        assertFalse(formattedQr.contains(FareCollector.FIELD_DELIMITER));
    }

    /**
     * Verifica que colector nulo, opción inválida o monto menor o igual a cero
     * lancen {@link IllegalArgumentException}.
     */
    @Test
    public void testInvalidCollectorOptionOrAmountThrowsException() {
        ClientAdapter client = new ClientAdapter(new IOFactory());
        FareCollector cardAdapter = new LegacyCardAdapter(new LegacyContactCardValidator());

        assertThrows(IllegalArgumentException.class, () -> client.processFare(null, "QR-1", 2000.0));
        assertThrows(IllegalArgumentException.class, () -> client.processFare(cardAdapter, "CARD-1", 0.0));
        assertThrows(IllegalArgumentException.class, () -> client.processFareByOption("99", "CARD-1", 2000.0));
    }
}