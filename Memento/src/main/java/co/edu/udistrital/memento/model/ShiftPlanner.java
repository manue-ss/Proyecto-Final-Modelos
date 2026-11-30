package co.edu.udistrital.memento.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Originador del patrón GoF Memento encargado de gestionar los turnos de conductores
 * y producir o restaurar puntos de control sin exponer su colección interna mutable.
 */
public class ShiftPlanner implements IShiftPlanner {

    private final List<DriverShift> shifts;

    /**
     * Inicializa un planificador de turnos vacío.
     */
    public ShiftPlanner() {
        this.shifts = new ArrayList<>();
    }

    @Override
    public void addShift(DriverShift shift) {
        if (shift == null) {
            throw new IllegalArgumentException("El turno no puede ser nulo.");
        }
        validateNoConflicts(shift);
        shifts.add(shift);
    }

    @Override
    public void removeShift(int index) {
        if (index < 0 || index >= shifts.size()) {
            throw new IndexOutOfBoundsException("Índice de turno inválido: " + index);
        }
        shifts.remove(index);
    }

    @Override
    public void clearShifts() {
        shifts.clear();
    }

    @Override
    public List<DriverShift> getShifts() {
        return List.copyOf(shifts);
    }

    @Override
    public ShiftSnapshot createSnapshot(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("La etiqueta del punto de control es obligatoria.");
        }
        return new ShiftSnapshot(label, LocalDateTime.now(), shifts);
    }

    @Override
    public void restore(ShiftSnapshot snapshot) {
        if (snapshot == null) {
            throw new IllegalArgumentException("El punto de control a restaurar no puede ser nulo.");
        }
        shifts.clear();
        shifts.addAll(snapshot.getShifts());
    }

    private void validateNoConflicts(DriverShift candidate) {
        for (DriverShift existing : shifts) {
            if (existing.shiftId().equalsIgnoreCase(candidate.shiftId())) {
                throw new IllegalArgumentException(
                        "Ya existe un turno registrado con el identificador '" + candidate.shiftId() + "'.");
            }
            if (existing.driverName().equalsIgnoreCase(candidate.driverName())
                    && existing.overlapsWith(candidate)) {
                throw new IllegalStateException(
                        "Conflicto laboral: el conductor '" + candidate.driverName()
                                + "' ya tiene un turno traslapado en ese horario.");
            }
        }
    }
}
