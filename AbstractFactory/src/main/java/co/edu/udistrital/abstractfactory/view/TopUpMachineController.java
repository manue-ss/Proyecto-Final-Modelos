package co.edu.udistrital.abstractfactory.view;

import co.edu.udistrital.abstractfactory.controller.Client;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Controlador FXML de la máquina de recarga y consulta de saldo.
 */
public class TopUpMachineController {

    private final String stationType;
    private final Client client;

    @FXML
    private Label stationBadge;

    @FXML
    private TextField credentialField;

    @FXML
    private TextField amountField;

    @FXML
    private Label statusLabel;

    /**
     * Construye el controlador de la máquina de recarga conectado al cliente caja negra.
     *
     * @param stationType nombre del tipo de estación seleccionada
     * @param client      cliente orquestador de la estación
     * @throws IllegalArgumentException si {@code stationType} o {@code client} son inválidos
     */
    public TopUpMachineController(String stationType, Client client) {
        if (stationType == null || stationType.isBlank()) {
            throw new IllegalArgumentException("El tipo de estación no puede ser nulo o vacío.");
        }
        if (client == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        this.stationType = stationType.trim();
        this.client = client;
    }

    @FXML
    private void initialize() {
        stationBadge.setText(stationType);
    }

    @FXML
    private void handleTopUp() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            boolean ok = client.topUpCredential(credentialField.getText(), amount);
            if (ok) {
                setStatus("Estado: Recarga exitosa por $" + amount + ".", "status-success");
            } else {
                setStatus("Estado: No fue posible completar la recarga.", "status-error");
            }
        } catch (NumberFormatException ex) {
            setStatus("Error: ingrese un monto numérico válido.", "status-error");
        } catch (IllegalArgumentException ex) {
            setStatus("Error: " + ex.getMessage(), "status-error");
        }
    }

    @FXML
    private void handleConsultBalance() {
        try {
            double balance = client.consultBalance(credentialField.getText());
            setStatus("Saldo actual disponible: $" + balance, "status-success");
        } catch (IllegalArgumentException ex) {
            setStatus("Error: " + ex.getMessage(), "status-error");
        }
    }

    private void setStatus(String message, String stateClass) {
        statusLabel.getStyleClass().removeAll("status-success", "status-error");
        statusLabel.getStyleClass().add(stateClass);
        statusLabel.setText(message);
    }
}
