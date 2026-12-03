package co.edu.udistrital.iterator.view;

/**
 * Abstracción de salida de la vista para mostrar resultados y errores de los
 * recorridos sin acoplar el controlador a un medio de presentación concreto.
 */
public interface IItineraryView {

    /**
     * Muestra la confirmación de registro de una nueva parada en el itinerario.
     *
     * @param stop       datos de la parada registrada
     * @param totalStops total de paradas acumuladas en el itinerario
     */
    void showStopAdded(StopViewData stop, int totalStops);

    /**
     * Informa que se inició o reinició un recorrido sobre el itinerario.
     *
     * @param mode    modo de recorrido iniciado
     * @param hasNext indica si existen paradas disponibles para avanzar
     */
    void showTraversalStarted(TraversalMode mode, boolean hasNext);

    /**
     * Muestra la parada obtenida al avanzar el iterador indicado.
     *
     * @param mode    modo de recorrido utilizado
     * @param stop    datos de la parada actual del cursor
     * @param hasMore indica si quedan más paradas después de la actual
     */
    void showNextStop(TraversalMode mode, StopViewData stop, boolean hasMore);

    /**
     * Informa que el iterador solicitado no tiene más paradas por recorrer.
     *
     * @param mode modo de recorrido agotado
     */
    void showTraversalExhausted(TraversalMode mode);

    /**
     * Informa que se intentó avanzar un recorrido que aún no ha sido iniciado.
     *
     * @param mode modo de recorrido no iniciado
     */
    void showTraversalNotStarted(TraversalMode mode);

    /**
     * Muestra el estado general del itinerario y de ambos cursores
     * independientes.
     *
     * @param corridorName      nombre del corredor
     * @param totalStops        cantidad total de paradas registradas
     * @param allActive         indica si el recorrido general fue iniciado
     * @param allHasNext        indica si el recorrido general tiene paradas
     *                          pendientes
     * @param accessibleActive  indica si el recorrido PMR fue iniciado
     * @param accessibleHasNext indica si el recorrido PMR tiene paradas
     *                          pendientes
     */
    void showItineraryStatus(
            String corridorName,
            int totalStops,
            boolean allActive,
            boolean allHasNext,
            boolean accessibleActive,
            boolean accessibleHasNext);

    /**
     * Muestra un mensaje de error controlado al usuario.
     *
     * @param errorMessage descripción del error
     */
    void showError(String errorMessage);
}
