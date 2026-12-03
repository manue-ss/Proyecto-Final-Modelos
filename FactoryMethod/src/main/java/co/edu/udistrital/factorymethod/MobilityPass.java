package co.edu.udistrital.factorymethod;

/**
 * Clase abstracta base que representa un pase de movilidad emitido mediante el
 * patrón Factory Method, encapsulando el documento del titular, el saldo
 * inicial, el costo de activación y las reglas comunes de validación y formato.
 */
public abstract class MobilityPass {

    /**
     * Delimitador de campos utilizado en el comprobante o cadena cruda del pase.
     */
    public static final String FIELD_DELIMITER = "|";

    private final String holderDocument;
    private final double initialBalance;
    private final double activationFee;

    /**
     * Inicializa los datos básicos de un pase de movilidad validando que el
     * documento no esté vacío y que los montos no sean negativos.
     *
     * @param holderDocument documento de identidad del pasajero
     * @param initialBalance saldo inicial asignado al pase
     * @param activationFee  costo de activación del pase
     * @throws IllegalArgumentException si el documento es nulo o está en blanco, o si
     *                                  {@code initialBalance} o {@code activationFee} es negativo
     */
    protected MobilityPass(String holderDocument, double initialBalance, double activationFee) {
        if (holderDocument == null || holderDocument.isBlank()) {
            throw new IllegalArgumentException("El documento del pasajero no puede ser nulo ni vacio.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo.");
        }
        if (activationFee < 0) {
            throw new IllegalArgumentException("El costo de activacion no puede ser negativo.");
        }
        this.holderDocument = holderDocument.trim();
        this.initialBalance = initialBalance;
        this.activationFee = activationFee;
    }

    /**
     * Obtiene el documento del titular del pase sin espacios externos.
     *
     * @return documento del pasajero
     */
    public String getHolderDocument() {
        return holderDocument;
    }

    /**
     * Obtiene el saldo inicial del pase.
     *
     * @return saldo inicial en moneda local
     */
    public double getInitialBalance() {
        return initialBalance;
    }

    /**
     * Obtiene el costo de activación del pase.
     *
     * @return costo de activación en moneda local
     */
    public double getActivationFee() {
        return activationFee;
    }

    /**
     * Calcula el valor total a pagar sumando el costo de activación y el saldo
     * inicial.
     *
     * @return total a cobrar al titular
     */
    public double getTotalCharge() {
        return activationFee + initialBalance;
    }

    /**
     * Obtiene el nombre del perfil asociado al pase.
     *
     * @return nombre del perfil
     */
    public abstract String getProfileName();

    /**
     * Obtiene la descripción de vigencia o modalidad del pase.
     *
     * @return descripción de vigencia
     */
    public abstract String getValidityDescription();

    /**
     * Obtiene la tarifa configurada para el perfil del pase.
     *
     * @return tarifa del pase
     */
    public abstract double getFareRate();

    /**
     * Construye el comprobante textual del pase separando cada campo con
     * {@link #FIELD_DELIMITER}.
     *
     * @return cadena cruda delimitada con los datos y valores del pase
     */
    public String toReceiptString() {
        return "Perfil: " + getProfileName()
                + FIELD_DELIMITER + "Documento: " + holderDocument
                + FIELD_DELIMITER + "Vigencia: " + getValidityDescription()
                + FIELD_DELIMITER + "Tarifa: $" + String.format("%.0f", getFareRate())
                + FIELD_DELIMITER + "Activacion: $" + String.format("%.0f", activationFee)
                + FIELD_DELIMITER + "Saldo Inicial: $" + String.format("%.0f", initialBalance)
                + FIELD_DELIMITER + "Total a Pagar: $" + String.format("%.0f", getTotalCharge());
    }

    /**
     * Devuelve la representación textual del pase delegando en
     * {@link #toReceiptString()}.
     *
     * @return cadena cruda delimitada del comprobante del pase
     */
    @Override
    public String toString() {
        return toReceiptString();
    }
}