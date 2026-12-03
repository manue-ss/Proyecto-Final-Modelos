package co.edu.udistrital.adapter;

/**
 * Adaptador que expone {@link ExternalQrTransitApi} bajo la interfaz uniforme
 * {@link FareCollector}, convirtiendo el monto a centavos y asociando el código
 * de ruta alimentadora.
 */
public class QrTransitAdapter implements FareCollector {

    /**
     * Código de ruta alimentadora predeterminado cuando no se especifica otro.
     */
    public static final String DEFAULT_FEEDER_ROUTE = "ALIM-01";

    private final ExternalQrTransitApi qrApi;
    private final String feederRouteCode;

    /**
     * Crea un adaptador para {@link ExternalQrTransitApi} usando la ruta
     * alimentadora predeterminada {@link #DEFAULT_FEEDER_ROUTE}.
     *
     * @param qrApi instancia adaptada de {@link ExternalQrTransitApi}
     * @throws IllegalArgumentException si {@code qrApi} es nulo
     */
    public QrTransitAdapter(ExternalQrTransitApi qrApi) {
        this(qrApi, DEFAULT_FEEDER_ROUTE);
    }

    /**
     * Crea un adaptador para {@link ExternalQrTransitApi} con una ruta
     * alimentadora específica.
     *
     * @param qrApi           instancia adaptada de {@link ExternalQrTransitApi}
     * @param feederRouteCode código de la ruta alimentadora
     * @throws IllegalArgumentException si {@code qrApi} es nulo o {@code feederRouteCode}
     *                                  es nulo o está en blanco
     */
    public QrTransitAdapter(ExternalQrTransitApi qrApi, String feederRouteCode) {
        if (qrApi == null) {
            throw new IllegalArgumentException("El validador QR externo (adaptee) no puede ser nulo.");
        }
        if (feederRouteCode == null || feederRouteCode.isBlank()) {
            throw new IllegalArgumentException("El código de ruta alimentadora no puede ser nulo o vacío.");
        }
        this.qrApi = qrApi;
        this.feederRouteCode = feederRouteCode.trim();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Traduce el monto en unidades monetarias a centavos enteros e invoca
     * {@link ExternalQrTransitApi#authorizeQrPayment(String, int, String)}.
     * </p>
     */
    @Override
    public String collectFare(String credentialId, double amount) {
        validateFareInput(credentialId, amount);
        int amountCents = (int) Math.round(amount * 100.0);
        if (amountCents <= 0) {
            throw new IllegalArgumentException("El monto del pasaje debe ser mayor que cero.");
        }
        String externalCode = qrApi.authorizeQrPayment(credentialId.trim(), amountCents, feederRouteCode);
        return "Validador: " + getValidatorName()
                + FIELD_DELIMITER + "Credencial QR: " + credentialId.trim()
                + FIELD_DELIMITER + "Ruta: " + feederRouteCode
                + FIELD_DELIMITER + "Monto: $" + String.format("%.0f", amount)
                + FIELD_DELIMITER + "Centavos Enviados: " + amountCents
                + FIELD_DELIMITER + "Estado Externo: " + externalCode;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getValidatorName() {
        return "Validador QR Alimentador";
    }

    /**
     * Valida que la credencial y el monto del pasaje sean válidos.
     *
     * @param credentialId identificador del código QR
     * @param amount       monto a cobrar
     * @throws IllegalArgumentException si la credencial está vacía o {@code amount <= 0}
     */
    private static void validateFareInput(String credentialId, double amount) {
        if (credentialId == null || credentialId.isBlank()) {
            throw new IllegalArgumentException("La credencial del pasajero no puede ser nula o vacía.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("El monto del pasaje debe ser mayor que cero.");
        }
    }
}