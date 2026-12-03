package co.edu.udistrital.iterator.model;

import java.util.NoSuchElementException;

/**
 * Interfaz Iterator del patrón GoF para recorrer secuencialmente las paradas de
 * un itinerario sin exponer la estructura interna de la colección.
 */
public interface StopIterator {

    /**
     * Verifica si existen más paradas por recorrer en la secuencia actual.
     *
     * @return {@code true} si hay al menos una parada pendiente; {@code false}
     *         si el recorrido finalizó
     */
    boolean hasNext();

    /**
     * Retorna la siguiente parada del recorrido y avanza el cursor interno.
     *
     * @return siguiente parada disponible
     *
     * @throws NoSuchElementException si no existen más paradas en el recorrido
     */
    Stop next();
}
