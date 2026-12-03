package co.edu.udistrital.factorymethod;

/**
 * Implementación concreta de {@link MobilityPass} para el perfil de adulto
 * mayor con tarifa preferencial.
 */
public class SeniorPass extends MobilityPass {

    /**
     * Tarifa preferencial configurada para adulto mayor.
     */
    public static final double PREFERENTIAL_FARE = 1450.0;

    /**
     * Costo de activación para el pase de adulto mayor.
     */
    public static final double SENIOR_ACTIVATION_FEE = 2500.0;

    /**
     * Crea un pase de adulto mayor con el documento y saldo inicial indicados.
     *
     * @param holderDocument documento del adulto mayor
     * @param initialBalance saldo inicial del pase
     * @throws IllegalArgumentException si el documento es inválido o el saldo es negativo
     */
    public SeniorPass(String holderDocument, double initialBalance) {
        super(holderDocument, initialBalance, SENIOR_ACTIVATION_FEE);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getProfileName() {
        return "Adulto Mayor";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getValidityDescription() {
        return "Tarifa Preferencial";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getFareRate() {
        return SENIOR_ACTIVATION_FEE;
    }
}