package co.edu.udistrital.abstractfactory.model.base;

import co.edu.udistrital.abstractfactory.model.IDisplay;

/**
 * Implementación base para pantallas informativas de estación.
 */
public abstract class AbstractDisplay implements IDisplay {

    private final String grantedLabel;
    private final String deniedLabel;
    private String lastDisplayedMessage;

    /**
     * Inicializa la pantalla con su mensaje base en espera y textos de
     * resultado.
     *
     * @param baseMessage  mensaje inicial en espera
     * @param grantedLabel título mostrado cuando el acceso es concedido
     * @param deniedLabel  título mostrado cuando el acceso es denegado
     *
     * @throws IllegalArgumentException si {@code baseMessage} es nulo o vacío
     */
    protected AbstractDisplay(String baseMessage, String grantedLabel,
            String deniedLabel) {
        if (baseMessage == null || baseMessage.isBlank()) {
            throw new IllegalArgumentException(
                    "El mensaje base de la pantalla no puede ser nulo o vacío.");
        }
        
        this.grantedLabel = grantedLabel;
        this.deniedLabel = deniedLabel;
        this.lastDisplayedMessage = baseMessage.trim();
    }

    @Override
    public void showMessage(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "El mensaje para la pantalla no puede ser vacío.");
        }
        this.lastDisplayedMessage = message.trim();
    }

    @Override
    public void showValidationResult(boolean granted, String detail) {
        String title = granted ? grantedLabel : deniedLabel;

        String cleanDetail = (detail == null || detail.isBlank())
                ? "" : System.lineSeparator() + detail.trim();

        this.lastDisplayedMessage = title + cleanDetail;
    }

    @Override
    public String getLastDisplayedMessage() {
        return lastDisplayedMessage;
    }
}
