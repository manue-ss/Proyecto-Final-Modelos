package co.edu.udistrital.adapter;

/**
 * Lectora legada de tarjetas de transporte por contacto con interfaz propia
 * incompatible con {@link FareCollector}.
 */
public class LegacyContactCardValidator {

    private String lastCardSerial;
    private double lastDebitedAmount;
    private int lastStatusCode;

    /**
     * Debita un valor de una tarjeta física por contacto.
     *
     * @param cardSerial serial de la tarjeta de contacto
     * @param fareValue  valor del pasaje a debitar (mayor que cero)
     * @return código numérico de operación ({@code 0} si la operación fue exitosa)
     * @throws IllegalArgumentException si el serial está vacío o el valor es menor o
     *                                  igual a cero
     */
    public int debitContactCard(String cardSerial, double fareValue) {
        if (cardSerial == null || cardSerial.isBlank()) {
            throw new IllegalArgumentException("El serial de tarjeta no puede ser nulo o vacío.");
        }
        if (fareValue <= 0) {
            throw new IllegalArgumentException("El valor del pasaje debe ser mayor que cero.");
        }
        this.lastCardSerial = cardSerial.trim();
        this.lastDebitedAmount = fareValue;
        this.lastStatusCode = 0;
        return lastStatusCode;
    }

    /**
     * Obtiene el último serial de tarjeta leído.
     *
     * @return último serial o {@code null} si aún no se ha realizado débito
     */
    public String getLastCardSerial() {
        return lastCardSerial;
    }

    /**
     * Obtiene el último valor debitado de la tarjeta.
     *
     * @return último valor debitado
     */
    public double getLastDebitedAmount() {
        return lastDebitedAmount;
    }

    /**
     * Obtiene el último código de estado numérico retornado por el lector.
     *
     * @return código de estado numérico
     */
    public int getLastStatusCode() {
        return lastStatusCode;
    }
}