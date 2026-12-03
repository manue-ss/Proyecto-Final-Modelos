package co.edu.udistrital.abstractfactory.model.domain;

/**
 * Entidad de dominio que gestiona el saldo e invariantes de seguridad de una
 * credencial de tránsito.
 */
public class TransitAccount {

    /**
     * Longitud máxima permitida para el identificador de credencial.
     */
    public static final int MAX_CREDENTIAL_LENGTH = 64;

    private final String credentialId;
    private double balance;

    /**
     * Crea una cuenta de tránsito con saldo inicial validado.
     *
     * @param credentialId   identificador único de la credencial
     * @param initialBalance saldo inicial finito no negativo
     *
     * @throws IllegalArgumentException si la credencial o el saldo inicial
     *                                  incumplen los invariantes
     */
    public TransitAccount(String credentialId, double initialBalance) {
        validateCredential(credentialId);

        if (!Double.isFinite(initialBalance) || initialBalance < 0) {
            throw new IllegalArgumentException(
                    "El saldo inicial debe ser un número finito no negativo.");
        }

        this.credentialId = credentialId.trim();
        this.balance = initialBalance;
    }

    /**
     * Valida que la credencial no sea nula, vacía, excesivamente larga ni
     * contenga caracteres de control.
     *
     * @param credentialId identificador a validar
     *
     * @throws IllegalArgumentException si el identificador es inválido
     */
    public static void validateCredential(String credentialId) {
        if (credentialId == null || credentialId.isBlank()) {
            throw new IllegalArgumentException(
                    "El identificador de la credencial no puede ser nulo o vacío.");
        }

        String trimmed = credentialId.trim();
        if (trimmed.length() > MAX_CREDENTIAL_LENGTH) {
            throw new IllegalArgumentException(
                    "La credencial excede la longitud máxima permitida ("
                    + MAX_CREDENTIAL_LENGTH + ").");
        }

        for (int i = 0; i < trimmed.length(); i++) {
            if (Character.isISOControl(trimmed.charAt(i))) {
                throw new IllegalArgumentException(
                        "La credencial contiene caracteres de control no permitidos.");
            }
        }
    }

    /**
     * Acredita un monto positivo verificando que no produzca desbordamiento
     * numérico.
     *
     * @param amount monto finito mayor que cero
     *
     * @throws IllegalArgumentException si el monto no es válido o desborda el
     *                                  saldo
     */
    public synchronized void credit(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "El monto de recarga debe ser un número finito mayor que cero.");
        }

        double updated = this.balance + amount;

        if (!Double.isFinite(updated)) {
            throw new IllegalArgumentException(
                    "La recarga excede el límite numérico permitido.");
        }

        this.balance = updated;
    }

    /**
     * Descuenta la tarifa indicada si existe saldo suficiente.
     *
     * @param fare tarifa finita mayor que cero
     *
     * @return {@code true} si el cobro fue efectuado; {@code false} por saldo
     *         insuficiente
     *
     * @throws IllegalArgumentException si la tarifa no es finita o es menor o
     *                                  igual a cero
     */
    public synchronized boolean deductFare(double fare) {
        if (!Double.isFinite(fare) || fare <= 0) {
            throw new IllegalArgumentException(
                    "La tarifa debe ser un número finito mayor que cero.");
        }
        
        if (this.balance < fare) {
            return false;
        }
        
        this.balance -= fare;
        return true;
    }

    /**
     * Retorna el identificador completo de la credencial.
     *
     * @return identificador normalizado
     */
    public String getCredentialId() {
        return credentialId;
    }

    /**
     * Retorna una representación enmascarada de la credencial para
     * comprobantes.
     *
     * @return identificador con prefijo {@code ****} y hasta los últimos 4
     *         caracteres
     */
    public String getMaskedCredentialId() {
        if (credentialId.length() <= 4) {
            return "****";
        }
        return "****" + credentialId.substring(credentialId.length() - 4);
    }

    /**
     * Retorna el saldo actual de la cuenta.
     *
     * @return saldo disponible
     */
    public synchronized double getBalance() {
        return balance;
    }
}
