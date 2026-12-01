package co.edu.udistrital.bridge.controller;

import co.edu.udistrital.bridge.model.alerts.AlertDispatchResult;
import co.edu.udistrital.bridge.model.alerts.ArrivalAlert;
import co.edu.udistrital.bridge.model.alerts.DelayAlert;
import co.edu.udistrital.bridge.model.alerts.DetourAlert;
import co.edu.udistrital.bridge.model.alerts.TravelerAlert;
import co.edu.udistrital.bridge.model.channels.IBroadcastChannel;
import co.edu.udistrital.bridge.view.IAlertOutput;
import java.util.List;

/**
 * Controlador caja negra que orquesta los casos de uso del sistema de alertas
 * al viajero sin exponer las concreciones del modelo hacia la vista.
 */
public class Client {

    private final IAlertOutput output;
    private final List<IBroadcastChannel> channels;
    private TravelerAlert activeAlert;

    /**
     * Construye el controlador con sus abstracciones de salida y canales
     * disponibles.
     *
     * @param output   abstracción de salida hacia la vista
     * @param channels lista de canales de difusión disponibles
     */
    public Client(IAlertOutput output, List<IBroadcastChannel> channels) {
        if (output == null) {
            throw new IllegalArgumentException(
                    "La salida de presentación no puede ser nula.");
        }
        if (channels == null || channels.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe existir al menos un canal de difusión.");
        }
        for (IBroadcastChannel channel : channels) {
            if (channel == null) {
                throw new IllegalArgumentException(
                        "Ningún canal registrado puede ser nulo.");
            }
        }

        this.output = output;
        this.channels = List.copyOf(channels);
    }

    /**
     * Retorna los nombres de los canales de difusión disponibles en el orden
     * registrado.
     *
     * @return lista inmutable de nombres de canales
     */
    public List<String> getAvailableChannelNames() {
        return channels.stream()
                .map(IBroadcastChannel::getChannelName)
                .toList();
    }

    /**
     * Indica si ya existe una alerta activa sobre la cual cambiar el canal.
     *
     * @return {@code true} si existe una alerta previa emitida
     */
    public boolean hasActiveAlert() {
        return activeAlert != null;
    }

    /**
     * Crea y emite una alerta de demora por el canal seleccionado.
     *
     * @param channelIndex índice base cero del canal seleccionado
     * @param routeCode    código de la ruta afectada
     * @param message      motivo de la demora
     * @param delayMinutes minutos estimados de retraso
     */
    public void dispatchDelayAlert(int channelIndex, String routeCode,
            String message, int delayMinutes) {
        execute(() -> {
            IBroadcastChannel channel = resolveChannel(channelIndex);
            TravelerAlert alert = new DelayAlert(channel, routeCode, message,
                    delayMinutes);
            dispatchAndStore(alert);
        });
    }

    /**
     * Crea y emite un aviso de desvío por el canal seleccionado.
     *
     * @param channelIndex      índice base cero del canal seleccionado
     * @param routeCode         código de la ruta afectada
     * @param message           descripción del desvío
     * @param alternateCorridor corredor alterno habilitado
     */
    public void dispatchDetourAlert(int channelIndex, String routeCode,
            String message, String alternateCorridor) {
        execute(() -> {
            IBroadcastChannel channel = resolveChannel(channelIndex);
            TravelerAlert alert = new DetourAlert(channel, routeCode,
                    message, alternateCorridor);
            dispatchAndStore(alert);
        });
    }

    /**
     * Crea y emite una alerta de próxima llegada por el canal seleccionado.
     *
     * @param channelIndex índice base cero del canal seleccionado
     * @param routeCode    código de la ruta que arriba
     * @param message      mensaje informativo de llegada
     * @param etaMinutes   tiempo estimado de llegada en minutos
     * @param platform     plataforma o andén de abordaje
     */
    public void dispatchArrivalAlert(
            int channelIndex,
            String routeCode,
            String message,
            int etaMinutes,
            String platform
    ) {
        execute(() -> {
            IBroadcastChannel channel = resolveChannel(channelIndex);
            TravelerAlert alert = new ArrivalAlert(channel, routeCode, message,
                    etaMinutes, platform);
            dispatchAndStore(alert);
        });
    }

    /**
     * Cambia dinámicamente el canal de la alerta activa y la vuelve a emitir.
     *
     * @param channelIndex índice base cero del nuevo canal seleccionado
     */
    public void switchChannelAndRedispatch(int channelIndex) {
        execute(() -> {
            if (activeAlert == null) {
                throw new IllegalStateException(
                        "No hay ninguna alerta activa para reenviar.");
            }

            IBroadcastChannel previousChannel = activeAlert.getChannel();
            IBroadcastChannel newChannel = resolveChannel(channelIndex);
            activeAlert.setChannel(newChannel);
            try {
                dispatchAndStore(activeAlert);
            }
            catch (RuntimeException ex) {
                activeAlert.setChannel(previousChannel);
                throw ex;
            }
        });
    }

    private IBroadcastChannel resolveChannel(int channelIndex) {
        if (channelIndex < 0 || channelIndex >= channels.size()) {
            throw new IllegalArgumentException(
                    "El canal seleccionado no es válido.");
        }
        return channels.get(channelIndex);
    }

    private void dispatchAndStore(TravelerAlert alert) {
        AlertDispatchResult result = alert.send();
        this.activeAlert = alert;
        output.displayDispatchResult(
                result.alertType(),
                result.channelName(),
                result.routeCode(),
                result.formattedOutput()
        );
    }

    private void execute(Runnable action) {
        try {
            action.run();
        }
        catch (IllegalArgumentException | IllegalStateException ex) {
            output.displayError(ex.getMessage());
        }
    }
}
