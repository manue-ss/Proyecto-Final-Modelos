package co.edu.udistrital.mediator;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;
import java.util.Locale;

/**
 * Fachada cliente con interfaz de consola basada en {@code CommonIO} para
 * solicitar paso en la interseccion multimodal y consultar que accesos quedan
 * en verde o rojo.
 */
public class ClientMediator {

    private final IIn input;
    private final IOut output;
    private final IntersectionCoordinator coordinator;

    /**
     * Construye el cliente con flujos de consola de {@link IOFactory} y una
     * interseccion multimodal preconfigurada con BRT, tranvia y paso peatonal.
     */
    public ClientMediator() {
        this(new IOFactory(), createDefaultCoordinator());
    }

    /**
     * Construye el cliente inyectando la fabrica de E/S y el coordinador de
     * interseccion.
     *
     * @param ioFactory   fabrica de componentes de consola
     * @param coordinator mediador de la interseccion multimodal
     * @throws IllegalArgumentException si {@code ioFactory} o {@code coordinator}
     *                                  es nulo
     */
    public ClientMediator(IOFactory ioFactory, IntersectionCoordinator coordinator) {
        if (ioFactory == null || coordinator == null) {
            throw new IllegalArgumentException("Las dependencias de ClientMediator no pueden ser nulas.");
        }
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
        this.coordinator = coordinator;
    }

    /**
     * Obtiene el coordinador de la interseccion asociado al cliente.
     *
     * @return instancia de {@link IntersectionCoordinator}
     */
    public IntersectionCoordinator getCoordinator() {
        return coordinator;
    }

    /**
     * Ejecuta el flujo interactivo por consola para solicitar paso y observar
     * los estados en verde y rojo.
     */
    public void run() {
        output.showLine("=== Coordinacion de Interseccion Multimodal (Patron Mediator) ===");
        boolean running = true;
        while (running) {
            output.showLine("Accesos registrados:");
            for (TrafficParticipant p : coordinator.getParticipants().values()) {
                output.showLine(" - " + p.getParticipantId() + " (" + p.getAccessName() + "): " + p.getSignalState());
            }
            output.showLine("1. Solicitar paso en verde | 2. Salir");
            output.show("Seleccione opcion: ");
            String option = input.nextLine().trim();

            try {
                if ("1".equals(option)) {
                    output.show("Ingrese ID de acceso (BRT, TRANVIA, PEATON): ");
                    String participantId = input.nextLine().trim().toUpperCase(Locale.ROOT);
                    String rawResult = coordinator.requestGreenPass(participantId);
                    output.showLine("=== ESTADO DE INTERSECCION ===");
                    output.showLine(LineBreakFormatter.format(rawResult, IntersectionMediator.FIELD_DELIMITER));
                } else if ("2".equals(option)) {
                    running = false;
                } else {
                    output.showError("Opcion no valida: " + option);
                }
            } catch (IllegalArgumentException ex) {
                output.showError(ex.getMessage());
            }
        }
    }

    /**
     * Crea un coordinador por defecto con los tres participantes multimodales.
     *
     * @return coordinador configurado
     */
    private static IntersectionCoordinator createDefaultCoordinator() {
        IntersectionCoordinator coord = new IntersectionCoordinator();
        coord.registerParticipant(new BrtsCorridor("BRT"));
        coord.registerParticipant(new TramCrossing("TRANVIA"));
        coord.registerParticipant(new PedestrianCrosswalk("PEATON"));
        return coord;
    }
}