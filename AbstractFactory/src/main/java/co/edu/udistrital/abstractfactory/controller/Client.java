package co.edu.udistrital.abstractfactory.controller;

import co.edu.udistrital.abstractfactory.model.IDisplay;
import co.edu.udistrital.abstractfactory.model.ITopUpMachine;
import co.edu.udistrital.abstractfactory.model.ITourniquet;
import co.edu.udistrital.abstractfactory.model.MechanismFactory;
import co.edu.udistrital.io.view.IOut;

/**
 * Cliente caja negra que orquesta los dispositivos creados por una {@link MechanismFactory}
 * sin exponer implementaciones concretas ni colaboradores internos.
 */
public class Client {

    private final ITourniquet tourniquet;
    private final IDisplay display;
    private final ITopUpMachine topUpMachine;
    private final IOut out;

    /**
     * Ensambla el cliente a partir de una fábrica abstracta de estación y una salida de texto.
     *
     * @param factory fábrica abstracta que provee torniquete, pantalla y terminal de recarga
     * @param out     abstracción de salida para reportar resultados y errores
     * @throws IllegalArgumentException si {@code factory} o {@code out} son nulos
     */
    public Client(MechanismFactory factory, IOut out) {
        if (factory == null) {
            throw new IllegalArgumentException("La fábrica de mecanismos no puede ser nula.");
        }
        if (out == null) {
            throw new IllegalArgumentException("La abstracción de salida no puede ser nula.");
        }
        this.tourniquet = factory.createTourniquet();
        this.display = factory.createDisplay();
        this.topUpMachine = factory.createTopUpMachine();
        this.out = out;
    }

    /**
     * Recarga una credencial, actualiza la pantalla y reporta el comprobante por {@link IOut}.
     *
     * @param credential identificador de la credencial
     * @param amount     monto finito mayor que cero a recargar
     * @return {@code true} si la recarga se realizó con éxito
     * @throws IllegalArgumentException si la credencial o el monto incumplen los invariantes
     */
    public boolean topUpCredential(String credential, double amount) {
        try {
            double previousBalance = topUpMachine.checkBalance(credential);
            boolean success = topUpMachine.topUp(credential, amount);
            if (!success) {
                display.showMessage("No fue posible completar la recarga.");
                out.showError(display.getLastDisplayedMessage());
                return false;
            }
            topUpMachine.printReceipt();
            display.showMessage("Recarga exitosa.");
            out.showLine("Saldo anterior: $" + previousBalance
                    + " | " + topUpMachine.getLastReceipt()
                    + " | Pantalla: " + display.getLastDisplayedMessage());
            return true;
        } catch (IllegalArgumentException ex) {
            out.showError(ex.getMessage());
            throw ex;
        }
    }

    /**
     * Valida el ingreso de un pasajero por el torniquete, actualiza la pantalla y bloquea tras el paso.
     *
     * @param credential identificador de la credencial presentada
     * @return {@code true} si el acceso fue concedido; {@code false} si fue denegado
     * @throws IllegalArgumentException si la credencial es nula o inválida
     */
    public boolean processPassengerEntry(String credential) {
        try {
            double balanceBefore = topUpMachine.checkBalance(credential);
            boolean granted = tourniquet.validateAccess(credential);
            display.showValidationResult(granted, tourniquet.getLastStatus());
            out.showLine("Estado inicial -> Saldo: $" + balanceBefore + " | Desbloqueado: false");
            out.showLine("Resultado paso -> Desbloqueado: " + tourniquet.isUnlocked()
                    + " | Pantalla: " + display.getLastDisplayedMessage());
            if (granted) {
                tourniquet.lock();
            }
            return granted;
        } catch (IllegalArgumentException ex) {
            out.showError(ex.getMessage());
            throw ex;
        }
    }

    /**
     * Consulta y muestra el saldo disponible de la credencial indicada.
     *
     * @param credential identificador de la credencial
     * @return saldo actual disponible
     * @throws IllegalArgumentException si la credencial es nula o inválida
     */
    public double consultBalance(String credential) {
        try {
            double balance = topUpMachine.checkBalance(credential);
            display.showMessage("Consulta de saldo: $" + balance);
            out.showLine(display.getLastDisplayedMessage());
            return balance;
        } catch (IllegalArgumentException ex) {
            out.showError(ex.getMessage());
            throw ex;
        }
    }
}
