package co.edu.udistrital.decorator.controller;

import co.edu.udistrital.decorator.model.BasicTrip;
import co.edu.udistrital.decorator.model.FareConfig;
import co.edu.udistrital.decorator.model.LuggageDecorator;
import co.edu.udistrital.decorator.model.NightServiceDecorator;
import co.edu.udistrital.decorator.model.TransferDecorator;
import co.edu.udistrital.decorator.model.TripAddon;
import co.edu.udistrital.decorator.model.TripBreakdown;
import co.edu.udistrital.decorator.model.UrbanTrip;
import co.edu.udistrital.decorator.view.ITripOutput;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Controlador de casos de uso que actúa como puente único entre la vista y el
 * modelo Decorator para configurar viajes urbanos y calcular su tarifa.
 */
public class Client {

    private final FareConfig fareConfig;
    private final ITripOutput output;
    private final Set<TripAddon> activeAddons;
    private String currentRouteName;
    private double currentBaseFare;
    private boolean tripInitialized;

    /**
     * Construye el controlador recibiendo la configuración tarifaria y la
     * abstracción de salida de la vista.
     *
     * @param fareConfig parámetros tarifarios del sistema
     * @param output abstracción de salida hacia el usuario
     */
    public Client(FareConfig fareConfig, ITripOutput output) {
        this.fareConfig = Objects.requireNonNull(fareConfig, "La configuración tarifaria no puede ser nula.");
        this.output = Objects.requireNonNull(output, "La salida de vista no puede ser nula.");
        this.activeAddons = EnumSet.noneOf(TripAddon.class);
        this.tripInitialized = false;
    }

    /**
     * Inicia un nuevo viaje urbano usando la tarifa base configurada por defecto.
     *
     * @param routeName nombre o código de la ruta
     */
    public void startDefaultTrip(String routeName) {
        startTrip(routeName, fareConfig.defaultBaseFare());
    }

    /**
     * Inicia un nuevo viaje urbano con una tarifa base específica y sin
     * adicionales activos.
     *
     * @param routeName nombre o código de la ruta
     * @param baseFare tarifa base del trayecto
     */
    public void startTrip(String routeName, double baseFare) {
        try {
            BasicTrip baseTrip = new BasicTrip(routeName, baseFare);
            this.currentRouteName = baseTrip.getRouteName();
            this.currentBaseFare = baseTrip.getCost();
            this.activeAddons.clear();
            this.tripInitialized = true;
            output.showTripBreakdown(buildBreakdown(baseTrip));
        } catch (IllegalArgumentException ex) {
            output.showError(ex.getMessage());
        }
    }

    /**
     * Activa o desactiva un adicional sobre el viaje actual y muestra el
     * desglose actualizado en vivo.
     *
     * @param addon adicional a alternar
     */
    public void toggleAddon(TripAddon addon) {
        if (!ensureTripInitialized()) {
            return;
        }
        if (addon == null) {
            output.showError("El adicional seleccionado no puede ser nulo.");
            return;
        }
        try {
            if (activeAddons.contains(addon)) {
                activeAddons.remove(addon);
            } else {
                activeAddons.add(addon);
            }
            UrbanTrip decoratedTrip = buildDecoratedTrip();
            output.showTripBreakdown(buildBreakdown(decoratedTrip));
        } catch (IllegalArgumentException ex) {
            output.showError(ex.getMessage());
        }
    }

    /**
     * Elimina todos los adicionales activos del viaje actual y muestra el
     * desglose base.
     */
    public void clearAddons() {
        if (!ensureTripInitialized()) {
            return;
        }
        activeAddons.clear();
        UrbanTrip baseTrip = buildDecoratedTrip();
        output.showTripBreakdown(buildBreakdown(baseTrip));
    }

    /**
     * Muestra el desglose completo del viaje actual si existe uno iniciado.
     */
    public void showCurrentBreakdown() {
        if (!ensureTripInitialized()) {
            return;
        }
        output.showTripBreakdown(buildBreakdown(buildDecoratedTrip()));
    }

    /**
     * Muestra las tarifas base y recargos vigentes del sistema.
     */
    public void showTariffRates() {
        output.showFareConfig(fareConfig);
    }

    /**
     * Retorna el desglose actual del viaje si ya fue inicializado.
     *
     * @return desglose inmutable opcional del viaje en curso
     */
    public Optional<TripBreakdown> getCurrentBreakdown() {
        if (!tripInitialized) {
            return Optional.empty();
        }
        return Optional.of(buildBreakdown(buildDecoratedTrip()));
    }

    private boolean ensureTripInitialized() {
        if (!tripInitialized) {
            output.showError("Debe iniciar un viaje urbano antes de aplicar adicionales.");
            return false;
        }
        return true;
    }

    private UrbanTrip buildDecoratedTrip() {
        UrbanTrip trip = new BasicTrip(currentRouteName, currentBaseFare);
        for (TripAddon addon : activeAddons) {
            trip = switch (addon) {
                case TRANSFER -> new TransferDecorator(trip, fareConfig.transferSurcharge());
                case LUGGAGE -> new LuggageDecorator(trip, fareConfig.luggageSurcharge());
                case NIGHT_SERVICE -> new NightServiceDecorator(trip, fareConfig.nightServiceSurcharge());
            };
        }
        return trip;
    }

    private TripBreakdown buildBreakdown(UrbanTrip trip) {
        List<TripAddon> addons = new ArrayList<>(activeAddons);
        return new TripBreakdown(
                currentRouteName,
                currentBaseFare,
                addons,
                trip.getDescription(),
                trip.getCost()
        );
    }
}
