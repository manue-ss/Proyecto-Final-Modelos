package co.edu.udistrital.abstractfactory.view;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * Controlador FXML de la pantalla de andén que muestra un único evento durante
 * 10 segundos y regresa automáticamente al estado base de espera.
 */
public class MessageScreenController {

    private static final Duration EVENT_DISPLAY_DURATION = Duration.seconds(10);

    private final String stationType;
    private final PauseTransition resetTimer;

    @FXML
    private Label stationBadge;

    @FXML
    private Circle statusDot;

    @FXML
    private VBox screenPanel;

    @FXML
    private Label headlineLabel;

    @FXML
    private Label detailLabel;

    @FXML
    private Label modeLabel;

    /**
     * Construye el controlador de pantalla para la estación indicada.
     *
     * @param stationType nombre del tipo de estación seleccionada
     *
     * @throws IllegalArgumentException si {@code stationType} es nulo o vacío
     */
    public MessageScreenController(String stationType) {
        if (stationType == null || stationType.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de estación no puede ser nulo o vacío.");
        }

        this.stationType = stationType.trim();
        this.resetTimer = new PauseTransition(EVENT_DISPLAY_DURATION);
        this.resetTimer.setOnFinished(e -> showBaseScreen());
    }

    @FXML
    private void initialize() {
        stationBadge.setText("ESTACIÓN " + stationType);
        showBaseScreen();
    }

    /**
     * Muestra un único evento informativo en pantalla durante 10 segundos.
     *
     * @param message texto del evento del sistema
     */
    public void appendMessage(String message) {
        showEvent(message, false);
    }

    /**
     * Muestra un único evento de error o rechazo en pantalla durante 10
     * segundos.
     *
     * @param errorMessage descripción del error o rechazo
     */
    public void appendError(String errorMessage) {
        showEvent(errorMessage, true);
    }

    private void showEvent(String rawMessage, boolean isError) {
        resetTimer.stop();
        String[] parts = splitTitleAndDetail(rawMessage, isError);
        headlineLabel.setText(parts[0]);
        detailLabel.setText(parts[1]);

        modeLabel.setText("Mostrando evento (10 s)");

        screenPanel.getStyleClass().removeAll("display-center-base",
                "display-center-success", "display-center-error");
        if (isError) {
            screenPanel.getStyleClass().add("display-center-error");
            statusDot.setFill(Color.web("#EF4444"));
        } else {
            screenPanel.getStyleClass().add("display-center-success");
            statusDot.setFill(Color.web("#22C55E"));
        }

        resetTimer.playFromStart();
    }

    private void showBaseScreen() {
        screenPanel.getStyleClass().removeAll("display-center-base",
                "display-center-success", "display-center-error");

        screenPanel.getStyleClass().add("display-center-base");
        statusDot.setFill(Color.web("#38BDF8"));

        headlineLabel.setText("BIENVENIDO");
        String standbyHint = "NFC".equalsIgnoreCase(stationType)
                ? "Acerque su tarjeta inteligente NFC al lector"
                : "Presente su código QR móvil frente al lector";
        detailLabel.setText(standbyHint);
        modeLabel.setText("En espera");
    }

    private String[] splitTitleAndDetail(String rawMessage, boolean isError) {
        if (rawMessage == null || rawMessage.isBlank()) {
            return new String[]{isError ? "AVISO" : "OPERACIÓN", ""};
        }
        String normalized = rawMessage.replace("\r\n", "\n").trim();
        int splitIndex = normalized.indexOf('\n');
        if (splitIndex > 0) {
            return new String[]{
                normalized.substring(0, splitIndex).trim(),
                normalized.substring(splitIndex + 1).trim()
            };
        }
        return new String[]{isError ? "OPERACIÓN RECHAZADA" : "INFORMACIÓN",
            normalized};
    }
}
