package co.edu.udistrital.adapter;

/**
 * Adaptador que expone {@link LegacyContactCardValidator} bajo la interfaz
 * uniforme {@link FareCollector}, traduciendo las llamadas de cobro hacia
 * {@link LegacyContactCardValidator#debitContactCard(String, double)}.
 */
public class LegacyCardAdapter implements FareCollector {

    private final LegacyContactCardValidator legacyValidator;

    /**
     * Crea un adaptador sobre la lectora legada de tarjetas de contacto
     * indicada.
     *
     * @param legacyValidator instancia adaptada de {@link LegacyContactCardValidator}
     * @throws IllegalArgumentException si {@code legacyValidator} es nulo
     */
    public LegacyCardAdapter(LegacyContactCardValidator legacyValidator) {
        if (legacyValidator == null) {
            throw new IllegalArgumentException("La lectora legada de tarjeta (adaptee) no puede ser nula.");
        }
        this.legacyValidator = legacyValidator;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Invoca {@link LegacyContactCardValidator#debitContactCard(String, double)} y
     * normaliza el código de retorno en un comprobante delimitado.
     * </p>
     */
    @Override
    public String collectFare(String credentialId, double amount) {
        if (credentialId == null || credentialId.isBlank()) {
            throw new IllegalArgumentException("La credencial del pasajero no puede ser nula o vacía.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("El monto del pasaje debe ser mayor que cero.");
        }
        int statusCode = legacyValidator.debitContactCard(credentialId.trim(), amount);
        String statusText = (statusCode == 0) ? "APROBADO_LEGADO (0)" : "RECHAZADO_LEGADO (" + statusCode + ")";
        return "Validador: " + getValidatorName()
                + FIELD_DELIMITER + "Tarjeta: " + credentialId.trim()
                + FIELD_DELIMITER + "Monto: $" + String.format("%.0f", amount)
                + FIELD_DELIMITER + "Resultado Lectora: " + statusText;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getValidatorName() {
        return "Lectora Legada de Contacto";
    }
}