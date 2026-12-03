package co.edu.udistrital.templatemethod;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;

/**
 * Fachada cliente con interfaz de consola basada en {@code CommonIO} para
 * seleccionar el tipo de abono y emitir el comprobante desglosado de
 * liquidacion.
 */
public class ClientTemplateMethod {

    private final IIn input;
    private final IOut output;
    private PassSettlementTemplate settlement;

    /**
     * Construye el cliente con flujos de consola de {@link IOFactory} y una
     * liquidacion {@link MonthlyPassSettlement} por defecto.
     */
    public ClientTemplateMethod() {
        this(new IOFactory(), new MonthlyPassSettlement());
    }

    /**
     * Construye el cliente inyectando la fabrica de E/S y la plantilla de
     * liquidacion.
     *
     * @param ioFactory  fabrica de componentes de consola
     * @param settlement estrategia/plantilla de liquidacion inicial
     * @throws IllegalArgumentException si {@code ioFactory} o {@code settlement}
     *                                  es nulo
     */
    public ClientTemplateMethod(IOFactory ioFactory, PassSettlementTemplate settlement) {
        if (ioFactory == null || settlement == null) {
            throw new IllegalArgumentException("Las dependencias de ClientTemplateMethod no pueden ser nulas.");
        }
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
        this.settlement = settlement;
    }

    /**
     * Obtiene la plantilla de liquidacion activa.
     *
     * @return instancia de {@link PassSettlementTemplate}
     */
    public PassSettlementTemplate getSettlement() {
        return settlement;
    }

    /**
     * Configura la plantilla de liquidacion activa.
     *
     * @param settlement nueva plantilla (no nula)
     * @throws IllegalArgumentException si {@code settlement} es nulo
     */
    public void setSettlement(PassSettlementTemplate settlement) {
        if (settlement == null) {
            throw new IllegalArgumentException("La plantilla de liquidacion no puede ser nula.");
        }
        this.settlement = settlement;
    }

    /**
     * Ejecuta el bucle interactivo por consola para liquidar abonos y mostrar
     * el comprobante desglosado.
     */
    public void run() {
        output.showLine("=== Liquidacion y Cierre de Abonos (Patron Template Method) ===");
        boolean running = true;
        while (running) {
            output.showLine("Tipo de abono activo: " + settlement.getPassTypeName());
            output.showLine("1. Seleccionar tipo de abono | 2. Liquidar abono | 3. Salir");
            output.show("Seleccione opcion: ");
            String option = input.nextLine().trim();

            try {
                if ("1".equals(option)) {
                    output.showLine("1. Mensual | 2. Estudiantil | 3. Corporativo");
                    output.show("Seleccione tipo: ");
                    String typeOpt = input.nextLine().trim();
                    PassSettlementTemplate chosen = switch (typeOpt) {
                        case "1" -> new MonthlyPassSettlement();
                        case "2" -> new StudentPassSettlement();
                        case "3" -> new CorporatePassSettlement();
                        default -> throw new IllegalArgumentException("Tipo de abono no valido: " + typeOpt);
                    };
                    setSettlement(chosen);
                    output.showLine("Tipo de abono seleccionado: " + chosen.getPassTypeName());
                } else if ("2".equals(option)) {
                    output.show("Ingrese nombre del titular: ");
                    String holder = input.nextLine().trim();
                    output.show("Ingrese monto base: ");
                    double amount = input.nextDouble();
                    String rawReceipt = settlement.settle(holder, amount);
                    output.showLine("=== COMPROBANTE DE LIQUIDACION ===");
                    output.showLine(LineBreakFormatter.format(rawReceipt, PassSettlementTemplate.FIELD_DELIMITER));
                } else if ("3".equals(option)) {
                    running = false;
                } else {
                    output.showError("Opcion no valida: " + option);
                }
            } catch (IllegalArgumentException ex) {
                output.showError(ex.getMessage());
            }
        }
    }
}