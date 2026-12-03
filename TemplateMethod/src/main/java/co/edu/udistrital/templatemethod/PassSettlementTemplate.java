package co.edu.udistrital.templatemethod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Clase abstracta del patron Template Method que define el algoritmo
 * invariante {@link #settle(String, double)} para liquidar y cerrar abonos de
 * movilidad manteniendo el orden estricto de pasos.
 */
public abstract class PassSettlementTemplate {

    /**
     * Delimitador de campos utilizado en los comprobantes crudos del modulo.
     */
    public static final String FIELD_DELIMITER = "|";

    private final List<String> executedSteps = new ArrayList<>();

    /**
     * Metodo plantilla final que ejecuta el flujo estricto de liquidacion:
     * validar titular y monto base, calcular ajuste/descuento propio del abono,
     * aplicar recargo administrativo si corresponde y emitir el comprobante.
     *
     * @param holderName nombre del titular del abono (no nulo ni vacio)
     * @param baseAmount monto base del abono (mayor que cero)
     * @return comprobante crudo delimitado por {@link #FIELD_DELIMITER}
     * @throws IllegalArgumentException si {@code holderName} es nulo o vacio o
     *                                  si {@code baseAmount <= 0}
     */
    public final String settle(String holderName, double baseAmount) {
        executedSteps.clear();

        validateHolderAndAmount(holderName, baseAmount);
        recordStep("VALIDATE_HOLDER_AND_AMOUNT");

        String normalizedHolder = holderName.trim();
        double adjustedAmount = calculatePassAdjustment(normalizedHolder, baseAmount);
        recordStep("CALCULATE_PASS_ADJUSTMENT");

        double finalAmount = applyAdministrativeSurcharge(normalizedHolder, baseAmount, adjustedAmount);
        recordStep("APPLY_ADMINISTRATIVE_SURCHARGE");

        String receipt = formatSettlementReceipt(normalizedHolder, baseAmount, adjustedAmount, finalAmount);
        recordStep("EMIT_RECEIPT");

        return receipt;
    }

    /**
     * Valida que el titular no sea nulo ni este en blanco y que el monto base
     * sea estrictamente mayor que cero.
     *
     * @param holderName nombre del titular
     * @param baseAmount monto base
     * @throws IllegalArgumentException si los datos son invalidos
     */
    protected void validateHolderAndAmount(String holderName, double baseAmount) {
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("El nombre del titular no puede ser nulo o vacio.");
        }
        if (baseAmount <= 0) {
            throw new IllegalArgumentException("El monto base debe ser mayor que cero.");
        }
    }

    /**
     * Calcula el monto ajustado (descuento o ajuste propio) segun el tipo de
     * abono.
     *
     * @param holderName titular normalizado
     * @param baseAmount monto base inicial
     * @return monto tras el ajuste propio del abono
     */
    protected abstract double calculatePassAdjustment(String holderName, double baseAmount);

    /**
     * Aplica un recargo administrativo si corresponde al tipo de abono. Por
     * defecto no agrega recargo adicional.
     *
     * @param holderName     titular normalizado
     * @param baseAmount     monto base inicial
     * @param adjustedAmount monto luego del ajuste propio del abono
     * @return monto final a cobrar
     */
    protected double applyAdministrativeSurcharge(String holderName, double baseAmount, double adjustedAmount) {
        return adjustedAmount;
    }

    /**
     * Construye el comprobante final crudo delimitado por
     * {@link #FIELD_DELIMITER}.
     *
     * @param holderName     titular normalizado
     * @param baseAmount     monto base inicial
     * @param adjustedAmount monto tras ajuste propio
     * @param finalAmount    monto total final
     * @return comprobante crudo sin saltos de linea
     */
    protected String formatSettlementReceipt(
            String holderName,
            double baseAmount,
            double adjustedAmount,
            double finalAmount
    ) {
        return "Abono: " + getPassTypeName()
                + FIELD_DELIMITER + "Titular: " + holderName
                + FIELD_DELIMITER + "Monto Base: $" + formatMoney(baseAmount)
                + FIELD_DELIMITER + "Tras Ajuste: $" + formatMoney(adjustedAmount)
                + FIELD_DELIMITER + "Total Final: $" + formatMoney(finalAmount);
    }

    /**
     * Formatea un valor monetario sin decimales con punto raiz.
     *
     * @param amount valor monetario
     * @return cadena formateada
     */
    protected static String formatMoney(double amount) {
        return String.format(Locale.ROOT, "%.0f", amount);
    }

    /**
     * Registra un paso ejecutado en orden dentro de la liquidacion.
     *
     * @param stepName nombre del paso
     */
    private void recordStep(String stepName) {
        executedSteps.add(stepName);
    }

    /**
     * Obtiene la secuencia ordenada de pasos ejecutados en la ultima
     * liquidacion.
     *
     * @return lista inmodificable de nombres de pasos
     */
    public List<String> getExecutedSteps() {
        return Collections.unmodifiableList(executedSteps);
    }

    /**
     * Obtiene el nombre del tipo de abono.
     *
     * @return nombre del tipo de abono
     */
    public abstract String getPassTypeName();
}