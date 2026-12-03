package co.edu.udistrital.factorymethod;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Clase cliente del patrón Factory Method que asocia las opciones de perfil con
 * sus respectivos {@link PassIssuer}, emite los pases y gestiona el flujo de
 * interacción por consola mediante {@link CommonIO}.
 */
public class ClientFactoryMethod {

    private final IIn in;
    private final IOut out;
    private final Map<String, PassIssuer> issuersByOption;

    /**
     * Construye el cliente utilizando una nueva instancia de {@link IOFactory}.
     */
    public ClientFactoryMethod() {
        this(new IOFactory());
    }

    /**
     * Construye el cliente obteniendo los flujos de entrada y salida de consola
     * desde la fábrica indicada.
     *
     * @param factory fábrica de componentes de E/S de consola
     * @throws NullPointerException si {@code factory} es nulo
     */
    public ClientFactoryMethod(IOFactory factory) {
        this(factory.consoleIn(), factory.consoleOut());
    }

    /**
     * Construye el cliente con los flujos de entrada y salida especificados y
     * registra los emisores disponibles por opción.
     *
     * @param in  abstracción de entrada de datos
     * @param out abstracción de salida de datos
     * @throws IllegalArgumentException si {@code in} o {@code out} es nulo
     */
    public ClientFactoryMethod(IIn in, IOut out) {
        if (in == null || out == null) {
            throw new IllegalArgumentException("Las entradas y salidas no pueden ser nulas.");
        }
        this.in = in;
        this.out = out;
        this.issuersByOption = new LinkedHashMap<>();
        this.issuersByOption.put("1", new StudentPassIssuer());
        this.issuersByOption.put("2", new SeniorPassIssuer());
        this.issuersByOption.put("3", new TouristPassIssuer());
    }

    /**
     * Emite un pase según la opción de perfil, documento y saldo inicial
     * indicados, notificando en consola y devolviendo la representación del pase.
     *
     * @param option         opción del perfil ({@code "1"}, {@code "2"} o {@code "3"})
     * @param document       documento del pasajero
     * @param initialBalance saldo inicial del pase
     * @return representación textual del pase emitido
     * @throws IllegalArgumentException si la opción no es válida o los datos del pase son inválidos
     */
    public String emitPass(String option, String document, double initialBalance) {
        PassIssuer issuer = issuersByOption.get(option);
        if (issuer == null) {
            throw new IllegalArgumentException("Opcion de perfil no valida: " + option);
        }
        MobilityPass pass = issuer.issuePass(document, initialBalance);
        out.showLine("[FACTORY-METHOD] Pase emitido para documento: " + pass.getHolderDocument());
        return pass.toString();
    }

    /**
     * Ejecuta el flujo interactivo por consola para seleccionar el perfil,
     * capturar el documento y el saldo inicial, emitir el pase y mostrar el
     * comprobante formateado.
     */
    public void run() {
        try {
            out.showLine("Seleccione perfil (1: Estudiante | 2: Adulto Mayor | 3: Visitante/Turistico):");
            String option = in.nextLine().trim();

            out.showLine("Ingrese el documento del pasajero:");
            String document = in.nextLine().trim();

            out.showLine("Ingrese el saldo inicial:");
            double initialBalance = in.nextDouble();

            String rawReceipt = emitPass(option, document, initialBalance);
            out.showLine("=== COMPROBANTE DE PASE ===");
            out.showLine(LineBreakFormatter.format(rawReceipt, MobilityPass.FIELD_DELIMITER));
        } catch (IllegalArgumentException ex) {
            out.showError(ex.getMessage());
        }
    }
}