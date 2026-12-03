package co.edu.udistrital.adapter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la traducción hacia
 * {@link ExternalQrTransitApi} y {@link LegacyContactCardValidator}, el
 * intercambio transparente bajo {@link FareCollector} y las validaciones de
 * entrada.
 */
public class FareCollectorAdapterTest {

    /**
     * Verifica que las clases adaptadas no implementan {@link FareCollector} y
     * que ambos adaptadores traducen los parámetros de forma exacta.
     */
    @Test
    public void testAdapteesDoNotImplementFareCollectorAndAdaptersTranslateAccurately() {
        assertFalse(FareCollector.class.isAssignableFrom(ExternalQrTransitApi.class));
        assertFalse(FareCollector.class.isAssignableFrom(LegacyContactCardValidator.class));

        ExternalQrTransitApi qrApi = new ExternalQrTransitApi();
        FareCollector qrCollector = new QrTransitAdapter(qrApi, "ALIM-12");
        String qrReceipt = qrCollector.collectFare("QR-9988", 2950.0);

        assertEquals("QR-9988", qrApi.getLastQrPayload());
        assertEquals(295000, qrApi.getLastCentsCharged());
        assertEquals("ALIM-12", qrApi.getLastRouteCode());
        assertTrue(qrReceipt.contains(FareCollector.FIELD_DELIMITER));
        assertFalse(qrReceipt.contains(System.lineSeparator()));

        LegacyContactCardValidator legacyCard = new LegacyContactCardValidator();
        FareCollector cardCollector = new LegacyCardAdapter(legacyCard);
        String cardReceipt = cardCollector.collectFare("CARD-7711", 2500.0);

        assertEquals("CARD-7711", legacyCard.getLastCardSerial());
        assertEquals(2500.0, legacyCard.getLastDebitedAmount());
        assertEquals(0, legacyCard.getLastStatusCode());
        assertTrue(cardReceipt.contains(FareCollector.FIELD_DELIMITER));
        assertFalse(cardReceipt.contains(System.lineSeparator()));
    }

    /**
     * Verifica el intercambio transparente de implementaciones de
     * {@link FareCollector} en una misma referencia de interfaz.
     */
    @Test
    public void testTransparentInterchangeabilityThroughFareCollectorInterface() {
        FareCollector collector = new QrTransitAdapter(new ExternalQrTransitApi());
        String firstResult = collector.collectFare("QR-01", 1450.0);
        assertTrue(firstResult.contains("Validador QR Alimentador"));

        collector = new LegacyCardAdapter(new LegacyContactCardValidator());
        String secondResult = collector.collectFare("CARD-01", 1450.0);
        assertTrue(secondResult.contains("Lectora Legada de Contacto"));
    }

    /**
     * Verifica que adaptees nulos o montos menores o iguales a cero lancen
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testNullAdapteeOrNonPositiveAmountThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new QrTransitAdapter(null));
        assertThrows(IllegalArgumentException.class, () -> new LegacyCardAdapter(null));

        FareCollector qrCollector = new QrTransitAdapter(new ExternalQrTransitApi());
        FareCollector cardCollector = new LegacyCardAdapter(new LegacyContactCardValidator());

        assertThrows(IllegalArgumentException.class, () -> qrCollector.collectFare("QR-01", 0.0));
        assertThrows(IllegalArgumentException.class, () -> qrCollector.collectFare("QR-01", -1500.0));
        assertThrows(IllegalArgumentException.class, () -> cardCollector.collectFare("CARD-01", 0.0));
        assertThrows(IllegalArgumentException.class, () -> cardCollector.collectFare("CARD-01", -500.0));
    }
}