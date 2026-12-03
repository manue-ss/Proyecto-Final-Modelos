package co.edu.udistrital.builder.model;

/**
 * Políticas de transbordo permitidas para una ruta de despacho expreso.
 */
public enum TransferPolicy {
    MULTIPLE_TRANSFERS("Múltiples transbordos habilitados"),
    TERMINAL_ONLY("Transbordo únicamente en terminales troncales"),
    DIRECT_NO_TRANSFER("Servicio directo sin transbordos");

    private final String description;

    TransferPolicy(String description) {
        this.description = description;
    }

    /**
     * Obtiene la descripción legible de la política de transbordo.
     *
     * @return descripción de la política
     */
    public String getDescription() {
        return description;
    }
}
