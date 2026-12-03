package co.edu.udistrital.proxy;

/**
 * Interfaz comun del patron Proxy para consultar rutas y actualizar tarifas
 * del catalogo maestro de transporte.
 */
public interface RouteCatalog {

    /**
     * Delimitador de campos utilizado en las respuestas crudas del catalogo.
     */
    String FIELD_DELIMITER = "|";

    /**
     * Consulta la informacion y tarifa vigente de una ruta por su codigo.
     *
     * @param routeCode codigo de la ruta (no nulo ni vacio)
     * @return representacion cruda delimitada por {@link #FIELD_DELIMITER}
     * @throws IllegalArgumentException si {@code routeCode} es nulo o vacio
     */
    String getRouteInfo(String routeCode);

    /**
     * Actualiza la tarifa de una ruta existente segun el rol del solicitante.
     *
     * @param routeCode codigo de la ruta (no nulo ni vacio)
     * @param newFare   nueva tarifa de la ruta (mayor que cero)
     * @param role      rol del usuario solicitante (no nulo ni vacio)
     * @return comprobante o estado crudo delimitado por {@link #FIELD_DELIMITER}
     * @throws IllegalArgumentException si {@code routeCode} o {@code role} es nulo o
     *                                  vacio, o si {@code newFare <= 0}
     * @throws SecurityException        si el rol no tiene permiso para modificar
     *                                  tarifas
     */
    String updateFare(String routeCode, double newFare, String role);
}