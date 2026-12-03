package co.edu.udistrital.command;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;

/**
 * Fachada cliente con interfaz de consola basada en {@code CommonIO} para
 * ejecutar ordenes de asignacion de anden y desvios o deshacer la ultima
 * accion mediante {@link DispatchInvoker}.
 */
public class ClientCommand {

    private final IIn input;
    private final IOut output;
    private final TerminalPlatformReceiver receiver;
    private final DispatchInvoker invoker;

    /**
     * Construye el cliente con flujos de consola de {@link IOFactory}, un
     * receptor de andenes y un invocador de comandos.
     */
    public ClientCommand() {
        this(new IOFactory(), new TerminalPlatformReceiver(), new DispatchInvoker());
    }

    /**
     * Construye el cliente inyectando explicitamente la fabrica de E/S, el
     * receptor y el invocador.
     *
     * @param ioFactory fabrica de componentes de consola
     * @param receiver  receptor de estado de andenes
     * @param invoker   invocador con pila de historial
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public ClientCommand(IOFactory ioFactory, TerminalPlatformReceiver receiver, DispatchInvoker invoker) {
        if (ioFactory == null || receiver == null || invoker == null) {
            throw new IllegalArgumentException("Las dependencias de ClientCommand no pueden ser nulas.");
        }
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
        this.receiver = receiver;
        this.invoker = invoker;
    }

    /**
     * Obtiene el receptor asociado al cliente.
     *
     * @return instancia de {@link TerminalPlatformReceiver}
     */
    public TerminalPlatformReceiver getReceiver() {
        return receiver;
    }

    /**
     * Obtiene el invocador asociado al cliente.
     *
     * @return instancia de {@link DispatchInvoker}
     */
    public DispatchInvoker getInvoker() {
        return invoker;
    }

    /**
     * Ejecuta el bucle interactivo por consola para asignar rutas, activar
     * desvios, deshacer la ultima orden y consultar el estado de andenes.
     */
    public void run() {
        output.showLine("=== Control de Andenes y Desvios en Terminal (Patron Command) ===");
        boolean running = true;
        while (running) {
            output.showLine("Estado actual: " + receiver.toRawStateString());
            output.showLine("1. Asignar ruta a anden | 2. Activar desvio temporal | 3. Deshacer (Undo) | 4. Salir");
            output.show("Seleccione opcion: ");
            String option = input.nextLine().trim();

            try {
                if ("1".equals(option)) {
                    output.show("Ingrese anden (ej. ANDEN-1): ");
                    String platform = input.nextLine().trim();
                    output.show("Ingrese codigo de ruta (ej. T12): ");
                    String route = input.nextLine().trim();

                    String rawResult = invoker.executeCommand(new AssignPlatformCommand(receiver, platform, route));
                    output.showLine("=== ORDEN EJECUTADA ===");
                    output.showLine(LineBreakFormatter.format(rawResult, TransitCommand.FIELD_DELIMITER));
                } else if ("2".equals(option)) {
                    output.show("Ingrese anden (ej. ANDEN-1): ");
                    String platform = input.nextLine().trim();
                    output.show("Ingrese desvio temporal (ej. DESVIO-CALLE-100): ");
                    String detour = input.nextLine().trim();

                    String rawResult = invoker.executeCommand(new SetDetourCommand(receiver, platform, detour));
                    output.showLine("=== DESVIO ACTIVADO ===");
                    output.showLine(LineBreakFormatter.format(rawResult, TransitCommand.FIELD_DELIMITER));
                } else if ("3".equals(option)) {
                    String rawUndo = invoker.undoLast();
                    output.showLine("=== ORDEN DESHECHA ===");
                    output.showLine(LineBreakFormatter.format(rawUndo, TransitCommand.FIELD_DELIMITER));
                } else if ("4".equals(option)) {
                    running = false;
                } else {
                    output.showError("Opcion no valida: " + option);
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                output.showError(ex.getMessage());
            }
        }
    }
}