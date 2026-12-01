package co.edu.udistrital.bridge.view;

import co.edu.udistrital.bridge.controller.Client;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import java.util.List;

/**
 * Interfaz de usuario en consola para combinar dinámicamente alertas al viajero
 * con distintos canales de difusión a través de {@link Client}.
 */
public class BridgeConsoleView {

    private static final int OPTION_DELAY = 1;
    private static final int OPTION_DETOUR = 2;
    private static final int OPTION_ARRIVAL = 3;
    private static final int OPTION_SWITCH_CHANNEL = 4;
    private static final int OPTION_EXIT = 0;

    private final Client client;
    private final IIn in;
    private final IOut out;

    /**
     * Construye la vista de consola con el controlador y las abstracciones de
     * I/O.
     *
     * @param client controlador de casos de uso
     * @param in     abstracción de entrada
     * @param out    abstracción de salida
     */
    public BridgeConsoleView(Client client, IIn in, IOut out) {
        if (client == null || in == null || out == null) {
            throw new IllegalArgumentException(
                    "El controlador y las abstracciones de E/S son obligatorios.");
        }
        this.client = client;
        this.in = in;
        this.out = out;
    }

    /**
     * Inicia el ciclo interactivo del menú hasta que el usuario decida salir.
     */
    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            Integer option = readInt("Seleccione una opción: ");
            if (option == null) {
                continue;
            }
            switch (option) {
                case OPTION_DELAY ->
                    handleDelayAlert();
                case OPTION_DETOUR ->
                    handleDetourAlert();
                case OPTION_ARRIVAL ->
                    handleArrivalAlert();
                case OPTION_SWITCH_CHANNEL ->
                    handleSwitchChannel();
                case OPTION_EXIT -> {
                    out.showLine("Finalizando centro de información al viajero.");
                    running = false;
                }
                default ->
                    out.showError("Opción no reconocida.");
            }
        }
        in.close();
    }

    private void printMenu() {
        out.showLine("");
        out.showLine("=== Centro de Información al Viajero (Patrón Bridge) ===");
        out.showLine(OPTION_DELAY + ". Emitir Alerta de Demora");
        out.showLine(OPTION_DETOUR + ". Emitir Aviso de Desvío");
        out.showLine(OPTION_ARRIVAL + ". Emitir Próxima Llegada");
        out.showLine(OPTION_SWITCH_CHANNEL + ". Cambiar canal de la última alerta y reemitir");
        out.showLine(OPTION_EXIT + ". Salir");
    }

    private void handleDelayAlert() {
        Integer channelIndex = selectChannelIndex();
        if (channelIndex == null) {
            return;
        }
        String routeCode = readText("Código de ruta: ");
        String message = readText("Mensaje de la alerta: ");
        Integer delayMinutes = readInt("Minutos estimados de demora: ");
        if (delayMinutes == null) {
            return;
        }
        client.dispatchDelayAlert(channelIndex, routeCode, message, delayMinutes);
    }

    private void handleDetourAlert() {
        Integer channelIndex = selectChannelIndex();
        if (channelIndex == null) {
            return;
        }
        String routeCode = readText("Código de ruta: ");
        String message = readText("Mensaje del desvío: ");
        String corridor = readText("Corredor vial alterno: ");
        client.dispatchDetourAlert(channelIndex, routeCode, message, corridor);
    }

    private void handleArrivalAlert() {
        Integer channelIndex = selectChannelIndex();
        if (channelIndex == null) {
            return;
        }
        String routeCode = readText("Código de ruta: ");
        String message = readText("Mensaje informativo: ");
        Integer etaMinutes = readInt("Minutos para la llegada: ");
        if (etaMinutes == null) {
            return;
        }
        String platform = readText("Plataforma o andén: ");
        client.dispatchArrivalAlert(channelIndex, routeCode, message, etaMinutes, platform);
    }

    private void handleSwitchChannel() {
        Integer channelIndex = selectChannelIndex();
        if (channelIndex == null) {
            return;
        }
        client.switchChannelAndRedispatch(channelIndex);
    }

    private Integer selectChannelIndex() {
        List<String> channels = client.getAvailableChannelNames();
        out.showLine("Canales de difusión disponibles:");
        for (int i = 0; i < channels.size(); i++) {
            out.showLine((i + 1) + ". " + channels.get(i));
        }
        Integer choice = readInt("Seleccione un canal: ");
        if (choice == null) {
            return null;
        }
        return choice - 1;
    }

    private String readText(String prompt) {
        out.show(prompt);
        return in.nextLine();
    }

    private Integer readInt(String prompt) {
        out.show(prompt);
        try {
            return in.nextInt();
        }
        catch (IllegalArgumentException ex) {
            out.showError(ex.getMessage());
            return null;
        }
    }
}
