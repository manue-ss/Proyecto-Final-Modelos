package co.edu.udistrital.abstractfactory.model;

/**
 * Contrato para las terminales de recarga y consulta de saldo.
 */
public interface ITopUpMachine {

    /**
     * Abona un monto positivo a la credencial indicada.
     *
     * @param credential identificador de la credencial
     * @param amount     monto finito mayor que cero a recargar
     *
     * @return {@code true} si la recarga se completó correctamente
     *
     * @throws IllegalArgumentException si la credencial o el monto son
     *                                  inválidos
     */
    boolean topUp(String credential, double amount);

    /**
     * Consulta el saldo disponible asociado a una credencial.
     *
     * @param credential identificador de la credencial
     *
     * @return saldo actual, o {@code 0.0} si la credencial no está registrada
     *
     * @throws IllegalArgumentException si la credencial es nula o inválida
     */
    double checkBalance(String credential);

    /**
     * Genera el comprobante de la última operación realizada.
     */
    void printReceipt();

    /**
     * Retorna el contenido del último comprobante generado.
     *
     * @return texto del último recibo
     */
    String getLastReceipt();
}
