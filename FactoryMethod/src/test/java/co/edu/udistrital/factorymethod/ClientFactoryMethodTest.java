package co.edu.udistrital.factorymethod;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar la emisión de pases, el formateo
 * con {@link LineBreakFormatter} y el manejo de entradas inválidas en
 * {@link ClientFactoryMethod}.
 */
public class ClientFactoryMethodTest {

    private final IOFactory ioFactory = new IOFactory();
    private ClientFactoryMethod client;

    /**
     * Inicializa una instancia limpia de {@link ClientFactoryMethod} antes de cada
     * prueba.
     */
    @BeforeEach
    public void setUp() {
        client = new ClientFactoryMethod(ioFactory);
    }

    /**
     * Verifica que {@link ClientFactoryMethod#emitPass} retorne un comprobante
     * delimitado sin saltos de línea y que {@link LineBreakFormatter#format} lo
     * transforme en líneas separadas.
     */
    @Test
    public void testEmitPassReturnsDelimitedReceiptAndFormatsWithLineBreakFormatter() {
        String rawReceipt = client.emitPass("1", "10506070", 4000.0);
        String formatted = LineBreakFormatter.format(rawReceipt, MobilityPass.FIELD_DELIMITER);

        assertTrue(rawReceipt.contains(MobilityPass.FIELD_DELIMITER));
        assertFalse(rawReceipt.contains(System.lineSeparator()));
        assertTrue(rawReceipt.contains("Perfil: Estudiante"));
        assertTrue(formatted.contains(System.lineSeparator()));
        assertFalse(formatted.contains(MobilityPass.FIELD_DELIMITER));
    }

    /**
     * Verifica que dependencias nulas o una opción de perfil inexistente lancen
     * {@link IllegalArgumentException} con el mensaje esperado.
     */
    @Test
    public void testInvalidOptionOrNullDependenciesThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new ClientFactoryMethod(null, ioFactory.consoleOut()));
        assertThrows(IllegalArgumentException.class, () -> new ClientFactoryMethod(ioFactory.consoleIn(), null));
        assertThrows(IllegalArgumentException.class, () -> client.emitPass("9", "10506070", 4000.0));
        assertEquals(
                "Opcion de perfil no valida: 9",
                assertThrows(IllegalArgumentException.class, () -> client.emitPass("9", "10506070", 4000.0)).getMessage()
        );
    }
}