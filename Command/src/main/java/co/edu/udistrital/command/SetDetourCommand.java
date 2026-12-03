package co.edu.udistrital.command;

/**
 * Comando concreto reversible que activa un desvio temporal sobre un anden en
 * {@link TerminalPlatformReceiver} y guarda el desvio previo para revertirlo.
 */
public class SetDetourCommand implements TransitCommand {

    private final TerminalPlatformReceiver receiver;
    private final String platformId;
    private final String detourRoute;
    private String previousDetour;
    private boolean executed;

    /**
     * Crea una orden de activacion de desvio temporal para un anden.
     *
     * @param receiver    receptor de andenes de la terminal
     * @param platformId  identificador del anden
     * @param detourRoute desvio temporal a activar
     * @throws IllegalArgumentException si {@code receiver}, {@code platformId} o
     *                                  {@code detourRoute} es invalido
     */
    public SetDetourCommand(TerminalPlatformReceiver receiver, String platformId, String detourRoute) {
        if (receiver == null) {
            throw new IllegalArgumentException("El receptor de andenes no puede ser nulo.");
        }
        if (platformId == null || platformId.isBlank()) {
            throw new IllegalArgumentException("El identificador de anden no puede ser nulo o vacio.");
        }
        if (detourRoute == null || detourRoute.isBlank()) {
            throw new IllegalArgumentException("El desvio temporal no puede ser nulo o vacio.");
        }
        this.receiver = receiver;
        this.platformId = platformId.trim().toUpperCase();
        this.detourRoute = detourRoute.trim().toUpperCase();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String execute() {
        this.previousDetour = receiver.setPlatformDetour(platformId, detourRoute);
        this.executed = true;
        return "Accion: ACTIVAR_DESVIO"
                + FIELD_DELIMITER + "Anden: " + platformId
                + FIELD_DELIMITER + "Desvio Anterior: " + previousDetour
                + FIELD_DELIMITER + "Desvio Activo: " + detourRoute;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String undo() {
        if (!executed) {
            throw new IllegalStateException("No se puede deshacer una orden de desvio que no ha sido ejecutada.");
        }
        receiver.restorePlatformDetour(platformId, previousDetour);
        this.executed = false;
        return "Accion: DESHACER_DESVIO"
                + FIELD_DELIMITER + "Anden: " + platformId
                + FIELD_DELIMITER + "Desvio Restaurado: " + previousDetour;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return "Activar desvio " + detourRoute + " en " + platformId;
    }
}