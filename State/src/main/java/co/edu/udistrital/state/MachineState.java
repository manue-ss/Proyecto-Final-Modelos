package co.edu.udistrital.state;

/**
 * Interfaz de estado del patron State para modelar el comportamiento de una
 * maquina expendedora de tarjetas segun su estado operativo actual.
 */
public interface MachineState {

    /**
     * Delimitador de campos utilizado en las respuestas crudas del modulo.
     */
    String FIELD_DELIMITER = "|";

    /**
     * Intenta comprar una tarjeta en la maquina expendedora.
     *
     * @param machine contexto de la maquina expendedora
     * @return resultado crudo de la operacion delimitado por
     *         {@link #FIELD_DELIMITER}
     */
    String buyCard(CardVendingMachine machine);

    /**
     * Intenta reponer tarjetas en la maquina expendedora.
     *
     * @param machine contexto de la maquina expendedora
     * @param amount  cantidad de tarjetas a reponer (debe ser mayor que cero)
     * @return resultado crudo de la reposicion delimitado por
     *         {@link #FIELD_DELIMITER}
     */
    String refillCards(CardVendingMachine machine, int amount);

    /**
     * Envia o reactiva la maquina desde/hacia mantenimiento operativo.
     *
     * @param machine contexto de la maquina expendedora
     * @return resultado crudo del cambio de mantenimiento delimitado por
     *         {@link #FIELD_DELIMITER}
     */
    String toggleMaintenance(CardVendingMachine machine);

    /**
     * Obtiene el nombre del estado operativo actual.
     *
     * @return nombre del estado
     */
    String getStateName();
}