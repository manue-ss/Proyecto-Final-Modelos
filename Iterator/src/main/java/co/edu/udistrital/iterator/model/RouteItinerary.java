package co.edu.udistrital.iterator.model;

import java.util.ArrayList;
import java.util.List;

/**
 * ConcreteAggregate del patrón GoF que almacena en orden las paradas de un
 * corredor y fabrica iteradores independientes para recorridos completos o
 * accesibles (PMR).
 */
public class RouteItinerary implements Itinerary {

    private final String corridorName;
    private final List<Stop> stops;

    /**
     * Construye un itinerario vacío para un corredor de transporte público.
     *
     * @param corridorName nombre del corredor
     *
     * @throws IllegalArgumentException si el nombre del corredor es nulo o está
     *                                  en blanco
     */
    public RouteItinerary(String corridorName) {
        if (corridorName == null || corridorName.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del corredor no puede ser nulo ni estar "
                    + "vacío.");
        }

        this.corridorName = corridorName.strip();
        this.stops = new ArrayList<>();
    }

    @Override
    public String getCorridorName() {
        return corridorName;
    }

    @Override
    public void addStop(Stop stop) {
        if (stop == null) {
            throw new IllegalArgumentException(
                    "La parada a agregar no puede ser nula.");
        }
        if (stops.contains(stop)) {
            throw new IllegalArgumentException(
                    "Ya existe una parada registrada con el código '%s'."
                            .formatted(stop.getCode()));
        }
        stops.add(stop);
    }

    @Override
    public int getStopCount() {
        return stops.size();
    }

    @Override
    public boolean isEmpty() {
        return stops.isEmpty();
    }

    @Override
    public StopIterator createAllStopsIterator() {
        return new AllStopsIterator(stops);
    }

    @Override
    public StopIterator createAccessibleStopsIterator() {
        return new AccessibleStopsIterator(stops);
    }
}
