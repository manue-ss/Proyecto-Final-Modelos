package co.edu.udistrital.abstractfactory.view;

import co.edu.udistrital.abstractfactory.controller.Client;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * Controlador FXML del torniquete con indicador visual tipo bombillo y cierre
 * automático a los 5 segundos.
 */
public class TourniquetController {

    private static final Duration AUTO_CLOSE_DELAY = Duration.seconds(5);

    private final String stationType;
    private final Client client;
    private final PauseTransition autoCloseTimer;

    @FXML
    private Label stationBadge;

    @FXML
    private TextField credentialField;

    @FXML
    private Circle bulbIndicator;

    @FXML
    private Label statusLabel;

    @FXML
    private Label detailLabel;

    /**
     * Construye el controlador del torniquete conectado al cliente caja negra.
     *
     * @param stationType nombre del tipo de estación seleccionada
     * @param client      cliente orquestador de la estación
     *
     * @throws IllegalArgumentException si {@code stationType} o {@code client}
     *                                  son inválidos
     */
    public TourniquetController(String stationType, Client client) {
        if (stationType == null || stationType.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de estación no puede ser nulo o vacío.");
        }
        if (client == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }
        
        this.stationType = stationType.trim();
        this.client = client;
        this.autoCloseTimer = new PauseTransition(AUTO_CLOSE_DELAY);
        this.autoCloseTimer.setOnFinished(e -> setClosedState("Cerrado", 
                "Cierre automático tras 5 segundos."));
    }

    @FXML
    private void initialize() {
        stationBadge.setText(stationType);
        setClosedState("Cerrado", "Presente su credencial para ingresar.");
    }

    @FXML
    private void handleValidateEntry() {
        autoCloseTimer.stop();
        try {
            boolean granted = client.processPassengerEntry(credentialField.getText());
            if (granted) {
                setOpenState();
                autoCloseTimer.playFromStart();
            } else {
                setClosedState("Cerrado", "Acceso denegado. Verifique su saldo o credencial.");
            }
        }
        catch (IllegalArgumentException ex) {
            setClosedState("Cerrado", ex.getMessage());
        }
    }

    @FXML
    private void handleCloseTourniquet() {
        autoCloseTimer.stop();
        setClosedState("Cerrado", "Cerrado manualmente.");
    }

    private void setOpenState() {
        bulbIndicator.setFill(Color.web("#16A34A"));
        bulbIndicator.setStroke(Color.web("#15803D"));
        bulbIndicator.setEffect(new DropShadow(12, Color.web("#22C55E")));
        statusLabel.setText("Abierto");
        detailLabel.setText("Pase adelante. Se cerrará en 5 segundos.");
    }

    private void setClosedState(String status, String detail) {
        bulbIndicator.setFill(Color.web("#DC2626"));
        bulbIndicator.setStroke(Color.web("#991B1B"));
        bulbIndicator.setEffect(new DropShadow(10, Color.web("#EF4444")));
        statusLabel.setText(status);
        detailLabel.setText(detail);
    }
}
