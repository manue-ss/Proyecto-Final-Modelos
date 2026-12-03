package co.edu.udistrital.state;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;

/**
 * Fachada cliente con interfaz de consola basada en {@code CommonIO} para
 * simular compra de tarjetas, agotamiento de stock, mantenimiento y
 * reposicion en {@link CardVendingMachine}.
 */
public class ClientState {

    private final IIn input;
    private final IOut output;
    private final CardVendingMachine machine;

    /**
     * Construye el cliente con flujos de consola de {@link IOFactory} y una
     * maquina expendedora con stock inicial de 2 tarjetas.
     */
    public ClientState() {
        this(new IOFactory(), new CardVendingMachine(2));
    }

    /**
     * Construye el cliente inyectando la fabrica de E/S y la maquina
     * expendedora.
     *
     * @param ioFactory fabrica de componentes de consola
     * @param machine   maquina expendedora de tarjetas
     * @throws IllegalArgumentException si {@code ioFactory} o {@code machine} es
     *                                  nulo
     */
    public ClientState(IOFactory ioFactory, CardVendingMachine machine) {
        if (ioFactory == null || machine == null) {
            throw new IllegalArgumentException("Las dependencias de ClientState no pueden ser nulas.");
        }
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
        this.machine = machine;
    }

    /**
     * Obtiene la maquina expendedora asociada al cliente.
     *
     * @return instancia de {@link CardVendingMachine}
     */
    public CardVendingMachine getMachine() {
        return machine;
    }

    /**
     * Ejecuta el flujo interactivo por consola para simular operaciones sobre
     * la maquina expendedora.
     */
    public void run() {
        output.showLine("=== Maquina Expendedora de Tarjetas (Patron State) ===");
        boolean running = true;
        while (running) {
            output.showLine("Estado: " + machine.getCurrentStateName() + " | Stock: " + machine.getStock());
            output.showLine("1. Comprar tarjeta | 2. Reponer tarjetas | 3. Alternar mantenimiento | 4. Salir");
            output.show("Seleccione opcion: ");
            String option = input.nextLine().trim();

            try {
                if ("1".equals(option)) {
                    String raw = machine.buyCard();
                    output.showLine("=== RESULTADO COMPRA ===");
                    output.showLine(LineBreakFormatter.format(raw, MachineState.FIELD_DELIMITER));
                } else if ("2".equals(option)) {
                    output.show("Ingrese cantidad a reponer: ");
                    int amount = input.nextInt();
                    String raw = machine.refillCards(amount);
                    output.showLine("=== RESULTADO REPOSICION ===");
                    output.showLine(LineBreakFormatter.format(raw, MachineState.FIELD_DELIMITER));
                } else if ("3".equals(option)) {
                    String raw = machine.toggleMaintenance();
                    output.showLine("=== RESULTADO MANTENIMIENTO ===");
                    output.showLine(LineBreakFormatter.format(raw, MachineState.FIELD_DELIMITER));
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