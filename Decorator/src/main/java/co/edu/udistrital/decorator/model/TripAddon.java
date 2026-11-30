package co.edu.udistrital.decorator.model;

/**
 * Adicionales configurables aplicables a un viaje urbano mediante decoradores.
 */
public enum TripAddon {
    TRANSFER("Transbordo integrado"),
    LUGGAGE("Equipaje en ruta troncal/aeropuerto"),
    NIGHT_SERVICE("Servicio nocturno");

    private final String displayName;

    TripAddon(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Retorna el nombre legible del adicional para presentación.
     *
     * @return nombre descriptivo del adicional
     */
    public String getDisplayName() {
        return displayName;
    }
}
