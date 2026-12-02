package co.edu.udistrital.memento.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Guardián (Caretaker) del patrón GoF Memento que conserva la secuencia de
 * puntos de control sin acceder al estado interno de los turnos.
 */
public class ShiftHistory implements IShiftHistory {

    private final List<ShiftSnapshot> snapshots = new ArrayList<>();

    @Override
    public void save(ShiftSnapshot snapshot) {
        if (snapshot == null) {
            throw new IllegalArgumentException(
                    "No se puede guardar un punto de control nulo.");
        }
        snapshots.add(snapshot);
    }

    @Override
    public ShiftSnapshot get(int index) {
        if (index < 0 || index >= snapshots.size()) {
            throw new IndexOutOfBoundsException(
                    "Índice de punto de control inválido: " + index);
        }
        return snapshots.get(index);
    }

    @Override
    public List<ShiftSnapshot> getAll() {
        return List.copyOf(snapshots);
    }

    @Override
    public int size() {
        return snapshots.size();
    }

    @Override
    public boolean isEmpty() {
        return snapshots.isEmpty();
    }
}
