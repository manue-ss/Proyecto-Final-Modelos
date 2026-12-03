package co.edu.udistrital.iterator.model;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * ConcreteIterator del patrón GoF que recorre solo las paradas accesibles (PMR)
 * en orden secuencial, manteniendo un cursor independiente.
 */
public class AccessibleStopsIterator implements StopIterator {

    private final List<Stop> stops;
    private int cursor;

    /**
     * Construye el iterador filtrado con una instantánea inmutable de las
     * paradas del itinerario.
     *
     * @param stops lista de paradas del itinerario
     *
     * @throws IllegalArgumentException si la lista es nula o contiene elementos
     *                                  nulos
     */
    public AccessibleStopsIterator(List<Stop> stops) {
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
        advanceToNextAccessible();
        return cursor < stops.size();
    }

    @Override
    public Stop next() {
        if (!hasNext()) {
            throw new NoSuchElementException(
                    "No hay más paradas accesibles (PMR) disponibles en el "
                    + "recorrido.");
        }
        return stops.get(cursor++);
    }

    private void advanceToNextAccessible() {
        while (cursor < stops.size() && !stops.get(cursor).isAccessiblePmr()) {
            cursor++;
        }
    }
}
