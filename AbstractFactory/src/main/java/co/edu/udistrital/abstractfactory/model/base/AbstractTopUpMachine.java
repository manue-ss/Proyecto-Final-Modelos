package co.edu.udistrital.abstractfactory.model.base;

import co.edu.udistrital.abstractfactory.model.ITopUpMachine;
import co.edu.udistrital.abstractfactory.model.domain.TransitAccount;
import co.edu.udistrital.abstractfactory.model.domain.TransitAccountRepository;

/**
 * Implementación base para terminales de recarga con enmascaramiento de credenciales en recibos.
 */
public abstract class AbstractTopUpMachine implements ITopUpMachine {

    private final TransitAccountRepository repository;
    private final String receiptTag;
    private String lastReceipt;

    /**
     * Inicializa la terminal de recarga con su repositorio y encabezado de comprobante.
     *
     * @param repository repositorio de cuentas de la tecnología correspondiente
     * @param receiptTag encabezado del comprobante generado
     * @throws IllegalArgumentException si el repositorio o la etiqueta son inválidos
     */
    protected AbstractTopUpMachine(TransitAccountRepository repository, String receiptTag) {
        if (repository == null) {
            throw new IllegalArgumentException("El repositorio de cuentas no puede ser nulo.");
        }
        if (receiptTag == null || receiptTag.isBlank()) {
            throw new IllegalArgumentException("La etiqueta del recibo no puede ser nula o vacía.");
        }
        this.repository = repository;
        this.receiptTag = receiptTag.trim();
        this.lastReceipt = "";
    }

    @Override
    public boolean topUp(String credential, double amount) {
        TransitAccount.validateCredential(credential);
        TransitAccount account = repository.findOrCreate(credential);
        account.credit(amount);
        this.lastReceipt = receiptTag
                + " | Credencial: " + account.getMaskedCredentialId()
                + " | Recarga: $" + amount
                + " | Nuevo saldo: $" + account.getBalance();
        return true;
    }

    @Override
    public double checkBalance(String credential) {
        TransitAccount.validateCredential(credential);
        TransitAccount account = repository.find(credential);
        return account == null ? 0.0 : account.getBalance();
    }

    @Override
    public void printReceipt() {
        if (lastReceipt.isBlank()) {
            this.lastReceipt = receiptTag + " | Sin transacciones recientes.";
        }
    }

    @Override
    public String getLastReceipt() {
        return lastReceipt;
    }
}
