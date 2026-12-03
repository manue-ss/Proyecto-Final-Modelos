package co.edu.udistrital.decorator.controller;

import java.util.List;

/**
 * DTO de salida del controlador con las tarifas vigentes listas para mostrar en
 * la vista sin exponer tipos del modelo.
 *
 * @param defaultBaseFare tarifa base por defecto
 * @param surcharges      lista inmutable de recargos configurados
 */
public record FareRates(double defaultBaseFare, List<AddonRate> surcharges) {

    /**
     * Valida la tarifa base y copia defensivamente la lista de recargos.
     *
     * @throws IllegalArgumentException si {@code defaultBaseFare} es negativo,
     *                                  {@code NaN} o infinito
     */
    public FareRates {
        validateAmount(defaultBaseFare, "tarifa base por defecto");
        surcharges = surcharges == null ? List.of() : List.copyOf(surcharges);
    }

    private static void validateAmount(double amount, String field) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0.0) {
            throw new IllegalArgumentException("El valor de " + field
                    + " no puede ser negativo ni inválido.");
        }
    }

    /**
     * Par etiqueta-monto de un recargo adicional.
     *
     * @param label  nombre legible del adicional
     * @param amount valor monetario del recargo
     */
    public record AddonRate(String label, double amount) {

        /**
         * Valida que la etiqueta no sea vacía y el monto sea finito no
         * negativo.
         *
         * @throws IllegalArgumentException si {@code label} es nulo/vacío o
         *                                  {@code amount} es negativo/inválido
         */
        public AddonRate {
            if (label == null || label.isBlank()) {
                throw new IllegalArgumentException(
                        "La etiqueta del adicional no puede ser nula ni vacía.");
            }
            validateAmount(amount, label);
        }
    }
}
