package co.edu.udistrital.factorymethod;

/**
 * Implementación concreta de {@link MobilityPass} para el perfil de
 * estudiante, con tarifa subsidiada y vigencia semestral.
 */
public class StudentPass extends MobilityPass {

    /**
     * Tarifa subsidiada por viaje para estudiantes.
     */
    public static final double SUBSIDIZED_FARE = 1450.0;

    /**
     * Costo de activación para el pase de estudiante.
     */
    public static final double STUDENT_ACTIVATION_FEE = 2500.0;

    /**
     * Crea un pase de estudiante con el documento y saldo inicial indicados.
     *
     * @param holderDocument documento del estudiante
     * @param initialBalance saldo inicial del pase
     * @throws IllegalArgumentException si el documento es inválido o el saldo es negativo
     */
    public StudentPass(String holderDocument, double initialBalance) {
        super(holderDocument, initialBalance, STUDENT_ACTIVATION_FEE);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getProfileName() {
        return "Estudiante";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getValidityDescription() {
        return "Vigencia Semestral";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getFareRate() {
        return SUBSIDIZED_FARE;
    }
}