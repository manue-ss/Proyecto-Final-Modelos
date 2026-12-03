package co.edu.udistrital.command;

/**
 * Interfaz comando reversible del patron Command para operaciones ejecutables y
 * deshacibles sobre el estado de andenes y desvios en la terminal.
 */
public interface TransitCommand {

    /**
     * Delimitador de campos utilizado en las cadenas crudas del modulo.
     */
    String FIELD_DELIMITER = "|";

    /**
     * Ejecuta la orden sobre el receptor correspondiente.
     *
     * @return comprobante o estado crudo delimitado por {@link #FIELD_DELIMITER}
     */
    String execute();

    /**
     * Revierte los efectos de la ultima ejecucion de este comando restaurando
     * el estado previo del receptor.
     *
     * @return comprobante o estado crudo tras deshacer delimitado por
     *         {@link #FIELD_DELIMITER}
     */
    String undo();

    /**
     * Obtiene una descripcion legible de la orden.
     *
     * @return descripcion de la orden
     */
    String getDescription();
}