package co.edu.udistrital.memento.model;

import java.util.List;

/**
 * Contrato del Guardián (Caretaker) en el patrón GoF Memento para almacenar
 * y recuperar puntos de control sin inspeccionar su contenido interno.
 */
public interface IShiftHistory {

    /** Guarda un punto de control al final del historial. */
    void save(ShiftSnapshot snapshot);

    /**
     * Recupera el punto de control ubicado en el índice base cero indicado.
     *
     * @throws IndexOutOfBoundsException si el índice está fuera de rango
     */
    ShiftSnapshot get(int index);

    /** Retorna una copia inmutable de los puntos de control almacenados. */
    List<ShiftSnapshot> getAll();

    /** Cantidad de puntos de control almacenados. */
    int size();

    /** Indica si el historial no tiene puntos de control. */
    boolean isEmpty();
}
