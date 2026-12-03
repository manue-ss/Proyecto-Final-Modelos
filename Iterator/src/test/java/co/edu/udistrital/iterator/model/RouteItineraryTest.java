package co.edu.udistrital.iterator.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias del modelo de dominio y del patrón Iterator.
 */
class RouteItineraryTest {

    @Test
    void allStopsIteratorTraversesEveryStopInInsertionOrder() {
        RouteItinerary itinerary = createSampleItinerary();

        StopIterator iterator = itinerary.createAllStopsIterator();
        List<String> codes = new ArrayList<>();
        while (iterator.hasNext()) {
            codes.add(iterator.next().getCode());
        }

        assertEquals(List.of("P-01", "P-02", "P-03", "P-04"), codes);
    }

    @Test
    void accessibleStopsIteratorFiltersOutNonAccessibleStopsStrictly() {
        RouteItinerary itinerary = createSampleItinerary();

        StopIterator iterator = itinerary.createAccessibleStopsIterator();
        List<Stop> accessibleStops = new ArrayList<>();
        while (iterator.hasNext()) {
            Stop stop = iterator.next();
            assertTrue(stop.isAccessiblePmr());
            accessibleStops.add(stop);
        }

        assertEquals(2, accessibleStops.size());
        assertEquals("P-01", accessibleStops.get(0).getCode());
        assertEquals("P-03", accessibleStops.get(1).getCode());
    }

    @Test
    void simultaneousIteratorsMaintainIndependentCursors() {
        RouteItinerary itinerary = createSampleItinerary();

        StopIterator firstAll = itinerary.createAllStopsIterator();
        StopIterator secondAll = itinerary.createAllStopsIterator();
        StopIterator accessible = itinerary.createAccessibleStopsIterator();

        assertEquals("P-01", firstAll.next().getCode());
        assertEquals("P-02", firstAll.next().getCode());

        assertEquals("P-01", secondAll.next().getCode());
        assertEquals("P-01", accessible.next().getCode());
        assertEquals("P-03", accessible.next().getCode());
        assertFalse(accessible.hasNext());

        assertEquals("P-03", firstAll.next().getCode());
        assertEquals("P-02", secondAll.next().getCode());
    }

    @Test
    void exhaustedIteratorsThrowNoSuchElementException() {
        RouteItinerary itinerary = createSampleItinerary();

        StopIterator allIterator = itinerary.createAllStopsIterator();
        while (allIterator.hasNext()) {
            allIterator.next();
        }
        assertThrows(NoSuchElementException.class, allIterator::next);

        StopIterator accessibleIterator =
                itinerary.createAccessibleStopsIterator();
        while (accessibleIterator.hasNext()) {
            accessibleIterator.next();
        }
        assertThrows(NoSuchElementException.class, accessibleIterator::next);
    }

    @Test
    void emptyAndNonAccessibleItinerariesReturnEmptyIterators() {
        RouteItinerary emptyItinerary = new RouteItinerary("Corredor Vacío");
        assertTrue(emptyItinerary.isEmpty());
        StopIterator emptyAll = emptyItinerary.createAllStopsIterator();
        assertFalse(emptyAll.hasNext());
        assertThrows(NoSuchElementException.class, emptyAll::next);

        RouteItinerary nonPmrItinerary =
                new RouteItinerary("Corredor Antiguo");
        nonPmrItinerary.addStop(
                new Stop("A-01", "Paradero Sur", "Sur", false));
        StopIterator accessible =
                nonPmrItinerary.createAccessibleStopsIterator();
        assertFalse(accessible.hasNext());
        assertThrows(NoSuchElementException.class, accessible::next);
    }

    @Test
    void domainValidatesNullsBlanksAndDuplicateStopCodes() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RouteItinerary(" "));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Stop(null, "Nombre", "Zona", true));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Stop("P-01", " ", "Zona", true));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Stop("P-01", "Nombre", "", false));

        RouteItinerary itinerary = new RouteItinerary("Corredor Centro");
        assertThrows(
                IllegalArgumentException.class,
                () -> itinerary.addStop(null));
        itinerary.addStop(
                new Stop("P-01", "Estación Central", "Centro", true));
        assertThrows(
                IllegalArgumentException.class,
                () -> itinerary.addStop(
                        new Stop("p-01", "Duplicada", "Centro", false)));
        assertEquals(1, itinerary.getStopCount());
    }

    @Test
    void existingIteratorsRemainIsolatedWhenStopsAreAddedLater() {
        RouteItinerary itinerary = createSampleItinerary();
        StopIterator allIterator = itinerary.createAllStopsIterator();
        StopIterator accessibleIterator =
                itinerary.createAccessibleStopsIterator();

        itinerary.addStop(new Stop("P-05", "Calle 26", "Centro", true));

        List<String> allCodes = new ArrayList<>();
        while (allIterator.hasNext()) {
            allCodes.add(allIterator.next().getCode());
        }
        List<String> accessibleCodes = new ArrayList<>();
        while (accessibleIterator.hasNext()) {
            accessibleCodes.add(accessibleIterator.next().getCode());
        }

        assertEquals(List.of("P-01", "P-02", "P-03", "P-04"), allCodes);
        assertEquals(List.of("P-01", "P-03"), accessibleCodes);
        assertEquals(5, itinerary.getStopCount());
    }

    @Test
    void accessibleIteratorDirectNextSkipsLeadingNonAccessibleStops() {
        RouteItinerary itinerary = new RouteItinerary("Corredor Occidente");
        itinerary.addStop(new Stop("O-01", "Calle 80", "Occidente", false));
        itinerary.addStop(new Stop("O-02", "Carrera 68", "Occidente", false));
        itinerary.addStop(new Stop("O-03", "Polo", "Centro", true));

        StopIterator iterator = itinerary.createAccessibleStopsIterator();

        assertEquals("O-03", iterator.next().getCode());
        assertFalse(iterator.hasNext());
    }

    @Test
    void iteratorConstructorsRejectNullListAndNullElements() {
        Stop validStop = new Stop("P-01", "Portal Norte", "Norte", true);
        List<Stop> listWithNull = Arrays.asList(validStop, null);

        assertThrows(
                IllegalArgumentException.class,
                () -> new AllStopsIterator(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> new AllStopsIterator(listWithNull));
        assertThrows(
                IllegalArgumentException.class,
                () -> new AccessibleStopsIterator(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> new AccessibleStopsIterator(listWithNull));
    }

    private RouteItinerary createSampleItinerary() {
        RouteItinerary itinerary =
                new RouteItinerary("Corredor Troncal Norte-Sur");
        itinerary.addStop(new Stop("P-01", "Portal Norte", "Norte", true));
        itinerary.addStop(new Stop("P-02", "Calle 100", "Norte", false));
        itinerary.addStop(new Stop("P-03", "Marly", "Centro", true));
        itinerary.addStop(
                new Stop("P-04", "Avenida Jiménez", "Centro", false));
        return itinerary;
    }
}
