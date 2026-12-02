package co.edu.udistrital.iterator.view;

/**
 * Modos de recorrido disponibles para mostrar en la vista del itinerario.
 */
public enum TraversalMode {

    /**
     * Recorrido secuencial completo para pasajeros sobre todas las paradas.
     */
    ALL_STOPS,
    /**
     * Recorrido filtrado para asistencia enfocado en paradas accesibles PMR.
     */
    ACCESSIBLE_PMR
}
