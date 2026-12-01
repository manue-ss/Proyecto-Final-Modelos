package co.edu.udistrital.builder.model;

import java.time.LocalTime;

/**
 * Constructor concreto para rutas troncales nocturnas directas, sin paradas
 * intermedias, sin transbordos y con frecuencia reducida.
 */
public class NightTrunkBuilder extends AbstractRouteBuilder {

    public static final String PROFILE_NAME = "Troncal Nocturno";
    public static final int MINIMUM_NIGHT_FREQUENCY_MINUTES = 30;

    /**
     * Inicializa el constructor en un estado limpio.
     */
    public NightTrunkBuilder() {
        reset();
    }

    @Override
    public RouteBuilder addStop(String stop) {
        // Las rutas troncales nocturnas operan en servicio directo sin paradas intermedias.
        return this;
    }

    @Override
    public RouteBuilder setSchedule(LocalTime departureTime, int frequencyMinutes) {
        if (frequencyMinutes <= 0) {
            return super.setSchedule(departureTime, frequencyMinutes);
        }
        int adjustedFrequency = Math.max(frequencyMinutes,
                MINIMUM_NIGHT_FREQUENCY_MINUTES);
        return super.setSchedule(departureTime, adjustedFrequency);
    }

    @Override
    public RouteBuilder setTransferPolicy(TransferPolicy transferPolicy) {
        if (transferPolicy == null) {
            throw new IllegalArgumentException(
                    "La política de transbordo es obligatoria.");
        }
        this.transferPolicy = TransferPolicy.DIRECT_NO_TRANSFER;
        return this;
    }

    @Override
    protected TransferPolicy defaultTransferPolicy() {
        return TransferPolicy.DIRECT_NO_TRANSFER;
    }

    @Override
    public String getProfileName() {
        return PROFILE_NAME;
    }
}
