package co.edu.udistrital.builder.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Base común para los constructores concretos de {@link ExpressRoute}.
 * Centraliza el estado parcial de construcción y el reinicio entre despachos.
 */
public abstract class AbstractRouteBuilder implements RouteBuilder {

    protected String origin;
    protected final List<String> stops = new ArrayList<>();
    protected String destination;
    protected LocalTime departureTime;
    protected int frequencyMinutes;
    protected TransferPolicy transferPolicy;

    @Override
    public RouteBuilder reset() {
        this.origin = null;
        this.stops.clear();
        this.destination = null;
        this.departureTime = null;
        this.frequencyMinutes = 0;
        this.transferPolicy = defaultTransferPolicy();
        return this;
    }

    @Override
    public RouteBuilder setOrigin(String origin) {
        this.origin = origin;
        return this;
    }

    @Override
    public RouteBuilder setDestination(String destination) {
        this.destination = destination;
        return this;
    }

    @Override
    public RouteBuilder setSchedule(LocalTime departureTime, int frequencyMinutes) {
        this.departureTime = departureTime;
        this.frequencyMinutes = frequencyMinutes;
        return this;
    }

    @Override
    public RouteBuilder setTransferPolicy(TransferPolicy transferPolicy) {
        this.transferPolicy = transferPolicy;
        return this;
    }

    @Override
    public ExpressRoute build() {
        return new ExpressRoute(
                getProfileName(),
                origin,
                stops,
                destination,
                departureTime,
                frequencyMinutes,
                transferPolicy);
    }

    /**
     * Define la política de transbordo por defecto tras reiniciar el
     * constructor.
     *
     * @return política de transbordo inicial
     */
    protected abstract TransferPolicy defaultTransferPolicy();
}
