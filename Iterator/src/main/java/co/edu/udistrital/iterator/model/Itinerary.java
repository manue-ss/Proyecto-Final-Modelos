package co.edu.udistrital.iterator.model;

/**
 * Interfaz Aggregate del patrón GoF que define el contrato de un itinerario de
 * paradas capaz de crear iteradores independientes para distintos modos de
 * recorrido.
 */
public interface Itinerary {

    /**
     * Retorna el nombre del corredor de transporte asociado al itinerario.
     *
     * @return nombre del corredor
     */
    String getCorridorName();

    /**
     * Agrega una nueva parada al final del itinerario.
     *
     * @param stop parada a registrar
     *
     * @throws IllegalArgumentException si la parada es nula o su código ya
     *                                  existe en el itinerario
     */
    void addStop(Stop stop);

    /**
     * Retorna la cantidad total de paradas registradas en el itinerario.
     *
     * @return número de paradas
     */
    int getStopCount();

    /**
     * Indica si el itinerario no contiene paradas registradas.
     *
     * @return {@code true} si está vacío; {@code false} en caso contrario
     */
    boolean isEmpty();

    /**
     * Crea un iterador independiente para recorrer todas las paradas en orden
     * secuencial.
     *
     * @return iterador de todas las paradas
     */
    StopIterator createAllStopsIterator();

    /**
     * Crea un iterador independiente para recorrer únicamente las paradas
     * accesibles (PMR).
     *
     * @return iterador filtrado de paradas accesibles
     */
    StopIterator createAccessibleStopsIterator();
}
