package co.edu.udistrital.abstractfactory.model.base;

import co.edu.udistrital.abstractfactory.model.IDisplay;

/**
 * Implementación base para pantallas informativas de estación.
 */
public abstract class AbstractDisplay implements IDisplay {

    private final String displayTag;
    private final String grantedLabel;
    private final String deniedLabel;
    private String lastDisplayedMessage;

    /**
     * Inicializa la pantalla con su etiqueta y textos de resultado.
     *
     * @param displayTag   identificador visual de la pantalla
     * @param grantedLabel texto mostrado cuando el acceso es concedido
     * @param deniedLabel  texto mostrado cuando el acceso es denegado
     * @throws IllegalArgumentException si {@code displayTag} es nulo o vacío
     */
    protected AbstractDisplay(String displayTag, String grantedLabel, String deniedLabel) {
        if (displayTag == null || displayTag.isBlank()) {
            throw new IllegalArgumentException("La etiqueta de pantalla no puede ser nula o vacía.");
        }
        this.displayTag = displayTag.trim();
        this.grantedLabel = grantedLabel;
        this.deniedLabel = deniedLabel;
        this.lastDisplayedMessage = "[" + this.displayTag + "] Sistema listo.";
    }

    @Override
    public void showMessage(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("El mensaje para la pantalla no puede ser vacío.");
        }
        this.lastDisplayedMessage = "[" + displayTag + "] " + message;
    }

    @Override
    public void showValidationResult(boolean granted, String detail) {
        String state = granted ? grantedLabel : deniedLabel;
        this.lastDisplayedMessage = "[" + displayTag + "] " + state + " - " + (detail == null ? "" : detail);
    }

    @Override
    public String getLastDisplayedMessage() {
        return lastDisplayedMessage;
    }
}
