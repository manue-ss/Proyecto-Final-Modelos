package co.edu.udistrital.adapter;

/**
 * Interfaz uniforme de cobro de pasajes esperada por el sistema central de
 * recaudo de transporte, independientemente del hardware o API externa del
 * validador utilizado en el vehículo o estación.
 */
public interface FareCollector {

    /**
     * Delimitador de campos utilizado en los comprobantes o respuestas crudas de
     * recaudo.
     */
    String FIELD_DELIMITER = "|";

    /**
     * Ejecuta el cobro de un pasaje para un identificador de medio de pago y un
     * monto determinado.
     *
     * @param credentialId identificador de la credencial (token QR o serial de tarjeta)
     * @param amount       monto del pasaje a cobrar (mayor que cero)
     * @return comprobante crudo delimitado por {@link #FIELD_DELIMITER} con el
     *         resultado del cobro
     * @throws IllegalArgumentException si la credencial es nula/vacía o el monto es
     *                                  menor o igual a cero
     */
    String collectFare(String credentialId, double amount);

    /**
     * Obtiene el nombre descriptivo del validador o adaptador activo.
     *
     * @return nombre del validador
     */
    String getValidatorName();
}