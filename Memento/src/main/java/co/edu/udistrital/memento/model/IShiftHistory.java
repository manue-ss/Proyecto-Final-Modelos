package co.edu.udistrital.memento.model;

import java.util.List;

/**
 * Contrato del Guardián (Caretaker) en el patrón GoF Memento para almacenar y recuperar puntos de control.
 */
public interface IShiftHistory {

    /**
     * Almacena un nuevo punto de control en el historial.
     *
     * @param snapshot memento a conservar
     */
    void save(ShiftSnapshot snapshot);

    /**
     * Recupera el punto de control correspondiente al índice indicado.
     *
     * @param index índice base cero en el historial
     * @return memento almacenado en dicha posición
     */
    ShiftSnapshot get(int index);

    /**
     * Retorna una lista inmutable con todos los puntos de control guardados.
     *
     * @return historial completo de puntos de control
     */
    List<ShiftSnapshot> getAll();

    /**
     * Obtiene la cantidad total de puntos de control almacenados.
     *
     * @return número de puntos de control
     */
    int size();

    /**
     * Indica si el historial no contiene puntos de control.
     *
     * @return {@code true} si el historial está vacío; {@code false} en caso contrario
     */
    boolean isEmpty();
}
