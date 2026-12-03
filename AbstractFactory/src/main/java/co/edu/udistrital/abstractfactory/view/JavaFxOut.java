package co.edu.udistrital.abstractfactory.view;

import co.edu.udistrital.io.view.IOut;
import javafx.application.Platform;

/**
 * Adaptador de {@link IOut} que redirige los mensajes del sistema hacia el controlador FXML de mensajes.
 */
public class JavaFxOut implements IOut {

    private final MessageScreenController messageController;

    /**
     * Construye el adaptador conectado al controlador de mensajes indicado.
     *
     * @param messageController controlador encargado de mostrar los mensajes del sistema
     * @throws IllegalArgumentException si {@code messageController} es nulo
     */
    public JavaFxOut(MessageScreenController messageController) {
        if (messageController == null) {
            throw new IllegalArgumentException("El controlador de mensajes no puede ser nulo.");
        }
        this.messageController = messageController;
    }

    @Override
    public void show(String message) {
        runOnFxThread(() -> messageController.appendMessage(message));
    }

    @Override
    public void showLine(String message) {
        runOnFxThread(() -> messageController.appendMessage(message));
    }

    @Override
    public void showError(String errorMessage) {
        runOnFxThread(() -> messageController.appendError(errorMessage));
    }

    private void runOnFxThread(Runnable task) {
        if (Platform.isFxApplicationThread()) {
            task.run();
        } else {
            Platform.runLater(task);
        }
    }
}
