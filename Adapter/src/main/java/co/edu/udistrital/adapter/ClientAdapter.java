package co.edu.udistrital.adapter;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fachada cliente del patrón Adapter que permite intercambiar de forma
 * transparente distintas implementaciones de {@link FareCollector} para cobrar
 * pasajes e interactuar con la consola mediante {@code CommonIO}.
 */
public class ClientAdapter {

    private final IIn input;
    private final IOut output;
    private final Map<String, FareCollector> collectorsByOption;

    /**
     * Construye el cliente con flujos de consola creados por {@link IOFactory} y
     * registra los adaptadores por defecto para QR y tarjeta de contacto.
     */
    public ClientAdapter() {
        this(new IOFactory());
    }

    /**
     * Construye el cliente obteniendo {@link IIn} e {@link IOut} desde la
     * fábrica indicada.
     *
     * @param ioFactory fábrica de componentes de E/S de consola
     * @throws IllegalArgumentException si {@code ioFactory} es nulo
     */
    public ClientAdapter(IOFactory ioFactory) {
        if (ioFactory == null) {
            throw new IllegalArgumentException("La fábrica de E/S no puede ser nula.");
        }
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
        this.collectorsByOption = createDefaultCollectors();
    }

    /**
     * Construye el cliente inyectando explícitamente las abstracciones de
     * entrada y salida.
     *
     * @param input  medio de entrada de datos
     * @param output medio de salida de datos
     * @throws IllegalArgumentException si {@code input} o {@code output} es nulo
     */
    public ClientAdapter(IIn input, IOut output) {
        if (input == null || output == null) {
            throw new IllegalArgumentException("Las entradas y salidas no pueden ser nulas.");
        }
        this.input = input;
        this.output = output;
        this.collectorsByOption = createDefaultCollectors();
    }

    /**
     * Ejecuta el cobro de un pasaje usando cualquier implementación de
     * {@link FareCollector} de forma intercambiable.
     *
     * @param collector    adaptador o recolector de tarifa a utilizar
     * @param credentialId credencial del pasajero (QR o serial de tarjeta)
     * @param amount       monto del pasaje (mayor que cero)
     * @return comprobante crudo delimitado por {@link FareCollector#FIELD_DELIMITER}
     * @throws IllegalArgumentException si {@code collector} es nulo, la credencial
     *                                  está vacía o {@code amount <= 0}
     */
    public String processFare(FareCollector collector, String credentialId, double amount) {
        if (collector == null) {
            throw new IllegalArgumentException("El recolector de tarifa no puede ser nulo.");
        }
        return collector.collectFare(credentialId, amount);
    }

    /**
     * Resuelve el {@link FareCollector} asociado a la opción indicada y ejecuta
     * el cobro del pasaje.
     *
     * @param option       opción de validador ({@code "1"} para QR, {@code "2"} para contacto)
     * @param credentialId credencial del pasajero
     * @param amount       monto del pasaje (mayor que cero)
     * @return comprobante crudo delimitado por {@link FareCollector#FIELD_DELIMITER}
     * @throws IllegalArgumentException si la opción no es válida o los parámetros de
     *                                  cobro son incorrectos
     */
    public String processFareByOption(String option, String credentialId, double amount) {
        FareCollector collector = (option != null) ? collectorsByOption.get(option.trim()) : null;
        if (collector == null) {
            throw new IllegalArgumentException("Opción de validador no válida: " + option);
        }
        return processFare(collector, credentialId, amount);
    }

    /**
     * Ejecuta el flujo interactivo por consola para seleccionar el validador,
     * ingresar la credencial y el monto, y mostrar el comprobante formateado.
     */
    public void run() {
        try {
            output.showLine("=== Recaudo Unificado de Pasajes (Patrón Adapter) ===");
            output.showLine("Seleccione validador (1: QR Operador Alimentador | 2: Tarjeta Contacto Legada):");
            String option = input.nextLine().trim();

            output.show("Ingrese código QR o serial de tarjeta: ");
            String credential = input.nextLine().trim();

            output.show("Ingrese monto del pasaje: ");
            double amount = input.nextDouble();

            String rawReceipt = processFareByOption(option, credential, amount);
            output.showLine("=== COMPROBANTE DE COBRO ===");
            output.showLine(LineBreakFormatter.format(rawReceipt, FareCollector.FIELD_DELIMITER));
        } catch (IllegalArgumentException ex) {
            output.showError(ex.getMessage());
        }
    }

    /**
     * Crea el mapa predeterminado de adaptadores disponibles por opción.
     *
     * @return mapa ordenado de opción a {@link FareCollector}
     */
    private static Map<String, FareCollector> createDefaultCollectors() {
        Map<String, FareCollector> map = new LinkedHashMap<>();
        map.put("1", new QrTransitAdapter(new ExternalQrTransitApi()));
        map.put("2", new LegacyCardAdapter(new LegacyContactCardValidator()));
        return map;
    }
}