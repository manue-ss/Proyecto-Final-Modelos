package co.edu.udistrital.bridge.view;

import co.edu.udistrital.io.view.IOut;

/**
 * Formateador de presentación en consola que delega la escritura real en {@link IOut}.
 */
public class AlertConsolePresenter implements IAlertOutput {

    private final IOut out;

    /**
     * Crea el presentador de consola sobre la abstracción de salida compartida.
     *
     * @param out abstracción de salida
     */
    public AlertConsolePresenter(IOut out) {
        if (out == null) {
            throw new IllegalArgumentException("La abstracción de salida no puede ser nula.");
        }
        this.out = out;
    }

    @Override
    public void displayDispatchResult(
            String alertType,
            String channelName,
            String routeCode,
            String formattedOutput
    ) {
        out.showLine("");
        out.showLine("=== Difusión de Alerta al Viajero ===");
        out.showLine("Tipo de alerta : " + alertType);
        out.showLine("Canal          : " + channelName);
        out.showLine("Ruta           : " + routeCode);
        out.showLine("Salida emitida : " + formattedOutput);
    }

    @Override
    public void displayError(String errorMessage) {
        out.showError("Error en difusión: " + errorMessage);
    }
}
