package co.edu.udistrital.iterator.controller;

import co.edu.udistrital.iterator.model.Itinerary;
import co.edu.udistrital.iterator.model.Stop;
import co.edu.udistrital.iterator.model.StopIterator;
import co.edu.udistrital.iterator.view.IItineraryView;
import co.edu.udistrital.iterator.view.StopViewData;
import co.edu.udistrital.iterator.view.TraversalMode;
import java.util.NoSuchElementException;

/**
 * Controlador de casos de uso que coordina las operaciones sobre el itinerario
 * y sus iteradores independientes, entregando los resultados a la vista.
 */
public class Client {

    private final Itinerary itinerary;
    private final IItineraryView view;
    private StopIterator allStopsIterator;
    private StopIterator accessibleStopsIterator;

    /**
     * Construye el controlador con sus colaboradores abstraídos.
     *
     * @param itinerary agregado de paradas del dominio
     * @param view      vista de salida para mostrar resultados y errores
     *
     * @throws IllegalArgumentException si alguno de los colaboradores es nulo
     */
    public Client(Itinerary itinerary, IItineraryView view) {
        if (itinerary == null) {
            throw new IllegalArgumentException(
                    "El itinerario no puede ser nulo.");
        }
        if (view == null) {
            throw new IllegalArgumentException(
                    "La vista de salida no puede ser nula.");
        }
        this.itinerary = itinerary;
        this.view = view;
    }

    /**
     * Registra una nueva parada en el itinerario del corredor.
     *
     * @param code          código identificador de la parada
     * @param name          nombre de la parada
     * @param zone          zona o sector de ubicación
     * @param accessiblePmr indica si es accesible para personas con movilidad
     *                      reducida
     */
    public void addStop(
            String code, String name, String zone, boolean accessiblePmr) {
        try {
            Stop stop = new Stop(code, name, zone, accessiblePmr);
            itinerary.addStop(stop);
            view.showStopAdded(toViewData(stop), itinerary.getStopCount());
        }
        catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Inicia o reinicia el iterador secuencial de todas las paradas (modo
     * pasajeros).
     */
    public void startAllStopsTraversal() {
        allStopsIterator = itinerary.createAllStopsIterator();
        view.showTraversalStarted(
                TraversalMode.ALL_STOPS, allStopsIterator.hasNext());
    }

    /**
     * Avanza a la siguiente parada en el recorrido general de pasajeros.
     */
    public void nextAllStop() {
        advanceTraversal(allStopsIterator, TraversalMode.ALL_STOPS);
    }

    /**
     * Inicia o reinicia el iterador filtrado de paradas accesibles PMR (modo
     * asistencia).
     */
    public void startAccessibleStopsTraversal() {
        accessibleStopsIterator = itinerary.createAccessibleStopsIterator();
        view.showTraversalStarted(
                TraversalMode.ACCESSIBLE_PMR,
                accessibleStopsIterator.hasNext());
    }

    /**
     * Avanza a la siguiente parada accesible en el recorrido de asistencia PMR.
     */
    public void nextAccessibleStop() {
        advanceTraversal(accessibleStopsIterator, TraversalMode.ACCESSIBLE_PMR);
    }

    /**
     * Muestra el estado actual del itinerario y de ambos iteradores
     * independientes.
     */
    public void showItineraryStatus() {
        boolean allActive = allStopsIterator != null;
        boolean allHasNext = allActive && allStopsIterator.hasNext();
        boolean accessibleActive = accessibleStopsIterator != null;
        boolean accessibleHasNext = accessibleActive
                && accessibleStopsIterator.hasNext();

        view.showItineraryStatus(
                itinerary.getCorridorName(),
                itinerary.getStopCount(),
                allActive,
                allHasNext,
                accessibleActive,
                accessibleHasNext);
    }

    private void advanceTraversal(StopIterator iterator, TraversalMode mode) {
        if (iterator == null) {
            view.showTraversalNotStarted(mode);
            return;
        }
        try {
            if (!iterator.hasNext()) {
                view.showTraversalExhausted(mode);
                return;
            }
            Stop current = iterator.next();
            view.showNextStop(
                    mode, toViewData(current), iterator.hasNext());
        }
        catch (NoSuchElementException e) {
            view.showError(e.getMessage());
        }
    }

    private StopViewData toViewData(Stop stop) {
        return new StopViewData(
                stop.getCode(),
                stop.getName(),
                stop.getZone(),
                stop.isAccessiblePmr());
    }
}
