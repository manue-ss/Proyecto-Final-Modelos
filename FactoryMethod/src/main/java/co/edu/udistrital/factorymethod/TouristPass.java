package co.edu.udistrital.factorymethod;

/**
 * Implementación concreta de {@link MobilityPass} para visitantes o turistas,
 * con vigencia limitada en días y tarifa plana.
 */
public class TouristPass extends MobilityPass {

    /**
     * Tarifa plana por viaje para el pase turístico.
     */
    public static final double FLAT_FARE = 2950.0;

    /**
     * Costo de activación para el pase turístico.
     */
    public static final double TOURIST_ACTIVATION_FEE = 5000.0;

    private final int validityDays;

    /**
     * Crea un pase turístico validando que el documento, el saldo y los días de
     * vigencia sean válidos.
     *
     * @param holderDocument documento del visitante o turista
     * @param initialBalance saldo inicial del pase
     * @param validityDays   cantidad de días de vigencia (mayor que cero)
     * @throws IllegalArgumentException si el documento es inválido, algún monto es
     *                                  negativo o {@code validityDays <= 0}
     */
    public TouristPass(String holderDocument, double initialBalance, int validityDays) {
        super(holderDocument, initialBalance, TOURIST_ACTIVATION_FEE);
        if (validityDays <= 0) {
            throw new IllegalArgumentException("La vigencia en dias del pase turistico debe ser mayor a cero.");
        }
        this.validityDays = validityDays;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getProfileName() {
        return "Visitante/Turistico";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getValidityDescription() {
        return "Vigencia " + validityDays + (validityDays == 1 ? " dia" : " dias") + " (Tarifa Plana)";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getFareRate() {
        return FLAT_FARE;
    }
}