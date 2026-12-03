package co.edu.udistrital.factorymethod;

/**
 * Creador concreto del patrón Factory Method encargado de instanciar
 * {@link TouristPass} con una vigencia en días configurada.
 */
public class TouristPassIssuer extends PassIssuer {

    /**
     * Vigencia predeterminada en días cuando no se especifica otra.
     */
    public static final int DEFAULT_TOURIST_DAYS = 3;

    private final int validityDays;

    /**
     * Crea un emisor turístico con la vigencia predeterminada de
     * {@link #DEFAULT_TOURIST_DAYS} días.
     */
    public TouristPassIssuer() {
        this(DEFAULT_TOURIST_DAYS);
    }

    /**
     * Crea un emisor turístico con una cantidad personalizada de días de
     * vigencia.
     *
     * @param validityDays cantidad de días de vigencia (mayor que cero)
     * @throws IllegalArgumentException si {@code validityDays <= 0}
     */
    public TouristPassIssuer(int validityDays) {
        if (validityDays <= 0) {
            throw new IllegalArgumentException("La vigencia en dias del pase turistico debe ser mayor a cero.");
        }
        this.validityDays = validityDays;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected MobilityPass createPass(String holderDocument, double initialBalance) {
        return new TouristPass(holderDocument, initialBalance, validityDays);
    }
}