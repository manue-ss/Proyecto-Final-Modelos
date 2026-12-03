package co.edu.udistrital.decorator.model;

/**
 * Parámetros tarifarios inmutables del sistema de transporte urbano.
 *
 * @param defaultBaseFare       tarifa base por defecto del pasaje
 * @param transferSurcharge     recargo por transbordo integrado
 * @param luggageSurcharge      recargo por equipaje en ruta troncal/aeropuerto
 * @param nightServiceSurcharge recargo por servicio nocturno
 */
public record FareConfig(
        double defaultBaseFare,
        double transferSurcharge,
        double luggageSurcharge,
        double nightServiceSurcharge) {

    /**
     * Valida que todas las tarifas y recargos configurados sean finitos y no
     * negativos.
     *
     * @throws IllegalArgumentException si algún monto configurado es negativo,
     *                                  {@code NaN} o infinito
     */
    public FareConfig {
        validateAmount(defaultBaseFare, "tarifa base por defecto");
        validateAmount(transferSurcharge, "transbordo integrado");
        validateAmount(luggageSurcharge, "equipaje");
        validateAmount(nightServiceSurcharge, "servicio nocturno");
    }

    private static void validateAmount(double amount, String field) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0.0) {
            throw new IllegalArgumentException("El valor configurado para "
                    + field + " no es válido.");
        }
    }
}
