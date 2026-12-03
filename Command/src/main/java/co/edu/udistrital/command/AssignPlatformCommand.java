package co.edu.udistrital.command;

/**
 * Comando concreto reversible que asigna una ruta a un anden en
 * {@link TerminalPlatformReceiver} y guarda el estado previo para deshacer.
 */
public class AssignPlatformCommand implements TransitCommand {

    private final TerminalPlatformReceiver receiver;
    private final String platformId;
    private final String newRouteCode;
    private String previousRouteCode;
    private boolean executed;

    /**
     * Crea una orden de asignacion de ruta a anden.
     *
     * @param receiver   receptor de andenes de la terminal
     * @param platformId identificador del anden
     * @param routeCode  codigo de ruta a asignar
     * @throws IllegalArgumentException si {@code receiver}, {@code platformId} o
     *                                  {@code routeCode} es invalido
     */
    public AssignPlatformCommand(TerminalPlatformReceiver receiver, String platformId, String routeCode) {
        if (receiver == null) {
            throw new IllegalArgumentException("El receptor de andenes no puede ser nulo.");
        }
        if (platformId == null || platformId.isBlank()) {
            throw new IllegalArgumentException("El identificador de anden no puede ser nulo o vacio.");
        }
        if (routeCode == null || routeCode.isBlank()) {
            throw new IllegalArgumentException("El codigo de ruta no puede ser nulo o vacio.");
        }
        this.receiver = receiver;
        this.platformId = platformId.trim().toUpperCase();
        this.newRouteCode = routeCode.trim().toUpperCase();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String execute() {
        this.previousRouteCode = receiver.assignRouteToPlatform(platformId, newRouteCode);
        this.executed = true;
        return "Accion: ASIGNAR_ANDEN"
                + FIELD_DELIMITER + "Anden: " + platformId
                + FIELD_DELIMITER + "Ruta Anterior: " + previousRouteCode
                + FIELD_DELIMITER + "Ruta Nueva: " + newRouteCode;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String undo() {
        if (!executed) {
            throw new IllegalStateException("No se puede deshacer una orden de asignacion que no ha sido ejecutada.");
        }
        receiver.restorePlatformRoute(platformId, previousRouteCode);
        this.executed = false;
        return "Accion: DESHACER_ASIGNACION"
                + FIELD_DELIMITER + "Anden: " + platformId
                + FIELD_DELIMITER + "Ruta Restaurada: " + previousRouteCode;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return "Asignar ruta " + newRouteCode + " a " + platformId;
    }
}