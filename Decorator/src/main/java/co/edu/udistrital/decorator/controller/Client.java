package co.edu.udistrital.decorator.controller;

import co.edu.udistrital.decorator.model.BasicTrip;
import co.edu.udistrital.decorator.model.FareConfig;
import co.edu.udistrital.decorator.model.LuggageDecorator;
import co.edu.udistrital.decorator.model.NightServiceDecorator;
import co.edu.udistrital.decorator.model.TransferDecorator;
import co.edu.udistrital.decorator.model.TripAddon;
import co.edu.udistrital.decorator.model.UrbanTrip;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Controlador de casos de uso y rol {@code Client} del patrón GoF Decorator:
 * actúa como puente único entre la vista y el modelo, ensamblando la cadena de
 * decoradores {@link UrbanTrip} y canalizando errores hacia {@link ITripOutput}.
 */
public class Client {

    private final FareConfig fareConfig;
    private final ITripOutput output;
    private final Set<TripAddon> activeAddons;
    private String currentRouteName;
    private double currentBaseFare;
    private TripSummary currentSummary;

    /**
     * Construye el controlador recibiendo la configuración tarifaria y la
     * abstracción de salida.
     *
     * @param fareConfig parámetros tarifarios del sistema
     * @param output     puerto de salida hacia la vista
     * @throws NullPointerException si {@code fareConfig} o {@code output} es
     *                              nulo
     */
    public Client(FareConfig fareConfig, ITripOutput output) {
        this.fareConfig = Objects.requireNonNull(fareConfig,
                "La configuración tarifaria no puede ser nula.");
        this.output = Objects.requireNonNull(output,
                "La salida de vista no puede ser nula.");
        this.activeAddons = EnumSet.noneOf(TripAddon.class);
    }

    /**
     * Inicia un nuevo viaje urbano usando la tarifa base configurada por
     * defecto.
     *
     * @param routeName nombre o código de la ruta
     */
    public void startDefaultTrip(String routeName) {
        startTrip(routeName, fareConfig.defaultBaseFare());
    }

    /**
     * Inicia un nuevo viaje urbano con una tarifa base específica y sin
     * adicionales activos. Si los parámetros son inválidos, notifica el error
     * por {@link ITripOutput#showError(String)}.
     *
     * @param routeName nombre o código de la ruta
     * @param baseFare  tarifa base del trayecto
     */
    public void startTrip(String routeName, double baseFare) {
        try {
            BasicTrip baseTrip = new BasicTrip(routeName, baseFare);
            this.currentRouteName = baseTrip.getRouteName();
            this.currentBaseFare = baseTrip.getCost();
            this.activeAddons.clear();
            this.currentSummary = buildSummary(baseTrip, activeAddons);
            output.showTripSummary(currentSummary);
        }
        catch (IllegalArgumentException ex) {
            output.showError(ex.getMessage());
        }
    }

    /**
     * Activa o desactiva el transbordo integrado sobre el viaje actual.
     */
    public void toggleTransfer() {
        toggleAddon(TripAddon.TRANSFER);
    }

    /**
     * Activa o desactiva el recargo por equipaje en ruta troncal o aeropuerto.
     */
    public void toggleLuggage() {
        toggleAddon(TripAddon.LUGGAGE);
    }

    /**
     * Activa o desactiva el recargo por servicio nocturno sobre el viaje
     * actual.
     */
    public void toggleNightService() {
        toggleAddon(TripAddon.NIGHT_SERVICE);
    }

    /**
     * Elimina todos los adicionales activos del viaje actual y muestra el
     * desglose base.
     */
    public void clearAddons() {
        if (!ensureTripInitialized()) {
            return;
        }
        applyAddons(EnumSet.noneOf(TripAddon.class));
    }

    /**
     * Muestra el desglose completo del viaje actual si existe uno iniciado.
     */
    public void showCurrentBreakdown() {
        if (!ensureTripInitialized()) {
            return;
        }
        output.showTripSummary(currentSummary);
    }

    /**
     * Muestra las tarifas base y recargos vigentes del sistema.
     */
    public void showTariffRates() {
        output.showFareRates(new FareRates(
                fareConfig.defaultBaseFare(),
                List.of(
                        new FareRates.AddonRate(
                                TripAddon.TRANSFER.getDisplayName(),
                                fareConfig.transferSurcharge()),
                        new FareRates.AddonRate(
                                TripAddon.LUGGAGE.getDisplayName(),
                                fareConfig.luggageSurcharge()),
                        new FareRates.AddonRate(
                                TripAddon.NIGHT_SERVICE.getDisplayName(),
                                fareConfig.nightServiceSurcharge())
                )
        ));
    }

    /**
     * Retorna el resumen actual del viaje si ya fue inicializado.
     *
     * @return resumen inmutable opcional del viaje en curso
     */
    public Optional<TripSummary> getCurrentSummary() {
        return Optional.ofNullable(currentSummary);
    }

    /**
     * Retorna la etiqueta descriptiva del transbordo integrado.
     *
     * @return nombre legible del adicional
     */
    public String getTransferLabel() {
        return TripAddon.TRANSFER.getDisplayName();
    }

    /**
     * Retorna la etiqueta descriptiva del recargo por equipaje.
     *
     * @return nombre legible del adicional
     */
    public String getLuggageLabel() {
        return TripAddon.LUGGAGE.getDisplayName();
    }

    /**
     * Retorna la etiqueta descriptiva del servicio nocturno.
     *
     * @return nombre legible del adicional
     */
    public String getNightServiceLabel() {
        return TripAddon.NIGHT_SERVICE.getDisplayName();
    }

    private void toggleAddon(TripAddon addon) {
        if (!ensureTripInitialized()) {
            return;
        }
        Set<TripAddon> nextAddons = activeAddons.isEmpty()
                ? EnumSet.noneOf(TripAddon.class)
                : EnumSet.copyOf(activeAddons);
        if (nextAddons.contains(addon)) {
            nextAddons.remove(addon);
        } else {
            nextAddons.add(addon);
        }
        applyAddons(nextAddons);
    }

    private void applyAddons(Set<TripAddon> nextAddons) {
        try {
            UrbanTrip decoratedTrip = buildDecoratedTrip(nextAddons);
            TripSummary nextSummary = buildSummary(decoratedTrip, nextAddons);
            activeAddons.clear();
            activeAddons.addAll(nextAddons);
            this.currentSummary = nextSummary;
            output.showTripSummary(currentSummary);
        }
        catch (IllegalArgumentException ex) {
            output.showError(ex.getMessage());
        }
    }

    private boolean ensureTripInitialized() {
        if (currentSummary == null) {
            output.showError(
                    "Debe iniciar un viaje urbano antes de aplicar adicionales.");
            return false;
        }
        return true;
    }

    private UrbanTrip buildDecoratedTrip(Set<TripAddon> addons) {
        UrbanTrip trip = new BasicTrip(currentRouteName, currentBaseFare);
        for (TripAddon addon : addons) {
            trip = switch (addon) {
                case TRANSFER ->
                    new TransferDecorator(trip, fareConfig.transferSurcharge());
                case LUGGAGE ->
                    new LuggageDecorator(trip, fareConfig.luggageSurcharge());
                case NIGHT_SERVICE ->
                    new NightServiceDecorator(trip, 
                            fareConfig.nightServiceSurcharge());
            };
        }
        return trip;
    }

    private TripSummary buildSummary(UrbanTrip trip, Set<TripAddon> addons) {
        List<String> addonNames = new ArrayList<>();
        for (TripAddon addon : addons) {
            addonNames.add(addon.getDisplayName());
        }
        return new TripSummary(
                currentRouteName,
                currentBaseFare,
                addonNames,
                trip.getDescription(),
                trip.getCost()
        );
    }
}
