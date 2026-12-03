package co.edu.udistrital.iterator.model;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * ConcreteIterator del patrón GoF que recorre secuencialmente todas las
 * paradas de un itinerario manteniendo un cursor independiente.
 */
public class AllStopsIterator implements StopIterator {

    private final List<Stop> stops;
    private int cursor;

    /**
     * Construye el iterador con una instantánea inmutable de las paradas del
     * itinerario.
     *
     * @param stops lista de paradas a recorrer en orden
     *
     * @throws IllegalArgumentException si la lista es nula o contiene elementos
     *                                  nulos
     */
    public AllStopsIterator(List<Stop> stops) {
        if (stops == null) {
            throw new IllegalArgumentException(
                    "La lista de paradas no puede ser nula.");
        }
        for (Stop stop : stops) {
            if (stop == null) {
                throw new IllegalArgumentException(
                        "La lista de paradas no puede contener elementos "
                        + "nulos.");
            }
        }
        this.stops = List.copyOf(stops);
        this.cursor = 0;
    }

    @Override
    public boolean hasNext() {
        return cursor < stops.size();
    }

    @Override
    public Stop next() {
        if (!hasNext()) {
            throw new NoSuchElementException(
                    "No hay más paradas disponibles en el recorrido general.");
        }
        return stops.get(cursor++);
    }
}
