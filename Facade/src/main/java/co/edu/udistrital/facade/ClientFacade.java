package co.edu.udistrital.facade;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;

/**
 * Fachada cliente con interfaz de consola basada en {@code CommonIO} para
 * despachar servicios y cerrar el turno mediante {@link TerminalDispatchFacade}.
 */
public class ClientFacade {

    private final IIn input;
    private final IOut output;
    private final TerminalDispatchFacade facade;

    /**
     * Construye el cliente con flujos de consola creados por {@link IOFactory} y
     * una fachada con unidades de ejemplo aprobadas.
     */
    public ClientFacade() {
        this(new IOFactory(), createDefaultFacade());
    }

    /**
     * Construye el cliente inyectando la fabrica de E/S y la fachada de
     * despacho.
     *
     * @param ioFactory fabrica de componentes de consola
     * @param facade    fachada de despacho de terminal
     * @throws IllegalArgumentException si {@code ioFactory} o {@code facade} es nulo
     */
    public ClientFacade(IOFactory ioFactory, TerminalDispatchFacade facade) {
        if (ioFactory == null || facade == null) {
            throw new IllegalArgumentException("Las dependencias de ClientFacade no pueden ser nulas.");
        }
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
        this.facade = facade;
    }

    /**
     * Obtiene la fachada de despacho utilizada por el cliente.
     *
     * @return instancia de {@link TerminalDispatchFacade}
     */
    public TerminalDispatchFacade getFacade() {
        return facade;
    }

    /**
     * Ejecuta el flujo interactivo por consola para despachar servicios y cerrar
     * el turno.
     */
    public void run() {
        output.showLine("=== Despacho de Unidades en Terminal (Patron Facade) ===");
        boolean running = true;
        while (running) {
            output.showLine("1. Despachar servicio | 2. Cerrar turno y salir");
            output.show("Seleccione opcion: ");
            String option = input.nextLine().trim();

            try {
                if ("1".equals(option)) {
                    output.show("Ingrese codigo de servicio: ");
                    String serviceCode = input.nextLine().trim();

                    output.show("Ingrese identificador de unidad: ");
                    String unitId = input.nextLine().trim();

                    String rawDispatch = facade.dispatchService(serviceCode, unitId);
                    output.showLine("=== DESPACHO REGISTRADO ===");
                    output.showLine(LineBreakFormatter.format(rawDispatch, TerminalDispatchFacade.FIELD_DELIMITER));
                } else if ("2".equals(option)) {
                    String rawClose = facade.closeShift();
                    output.showLine("=== CIERRE DE TURNO ===");
                    output.showLine(LineBreakFormatter.format(rawClose, TerminalDispatchFacade.FIELD_DELIMITER));
                    running = false;
                } else {
                    output.showError("Opcion no valida: " + option);
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                output.showError(ex.getMessage());
            }
        }
    }

    /**
     * Crea una fachada inicial con unidades preoperacionales aprobadas para
     * pruebas interactivas en consola.
     *
     * @return fachada configurada
     */
    private static TerminalDispatchFacade createDefaultFacade() {
        TerminalDispatchFacade defaultFacade = new TerminalDispatchFacade();
        defaultFacade.approveUnitForService("BUS-101");
        defaultFacade.approveUnitForService("BUS-102");
        defaultFacade.approveUnitForService("BUS-103");
        return defaultFacade;
    }
}