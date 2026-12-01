package co.edu.udistrital.builder.model;

/**
 * Constructor concreto para rutas expresas diurnas con múltiples paradas intermedias
 * y soporte de transbordos.
 */
public class DaytimeExpressBuilder extends AbstractRouteBuilder {

    public static final String PROFILE_NAME = "Expreso Diurno";

    /**
     * Inicializa el constructor en un estado limpio.
     */
    public DaytimeExpressBuilder() {
        reset();
    }

    @Override
    public RouteBuilder addStop(String stop) {
        if (stop == null || stop.isBlank()) {
            throw new IllegalArgumentException(
                    "La parada intermedia no puede estar vacía.");
        }
        this.stops.add(stop.trim());
        return this;
    }

    @Override
    protected TransferPolicy defaultTransferPolicy() {
        return TransferPolicy.MULTIPLE_TRANSFERS;
    }

    @Override
    public String getProfileName() {
        return PROFILE_NAME;
    }
}
