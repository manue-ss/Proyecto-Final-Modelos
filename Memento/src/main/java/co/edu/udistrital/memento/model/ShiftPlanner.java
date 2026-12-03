package co.edu.udistrital.memento.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Originador del patrón GoF Memento. Administra los turnos actuales y crea o
 * restaura instantáneas privadas sin exponer su lista mutable interna.
 */
public class ShiftPlanner implements IShiftPlanner {

    private final List<DriverShift> shifts = new ArrayList<>();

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
            throw new IndexOutOfBoundsException(
                    "Índice de turno inválido: " + index);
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
            throw new IllegalArgumentException(
                    "La etiqueta del punto de control es obligatoria.");
        }
        return new PlannerMemento(label.trim(), LocalDateTime.now(), shifts);
    }

    @Override
    public void restore(ShiftSnapshot snapshot) {
        if (!(snapshot instanceof PlannerMemento memento)) {
            throw new IllegalArgumentException(
                    "El punto de control es nulo o no pertenece "
                    + "al planificador.");
        }
        
        shifts.clear();
        shifts.addAll(memento.shifts());
    }

    private void validateNoConflicts(DriverShift candidate) {
        for (DriverShift existing : shifts) {
            if (existing.shiftId().equalsIgnoreCase(candidate.shiftId())) {
                throw new IllegalArgumentException(
                        "Ya existe un turno con el identificador '"
                        + candidate.shiftId() + "'.");
            }
            if (existing.driverName().equalsIgnoreCase(candidate.driverName())
                    && existing.overlapsWith(candidate)) {
                throw new IllegalStateException(
                        "Conflicto laboral: el conductor '"
                        + candidate.driverName()
                        + "' ya tiene un turno traslapado.");
            }
            if (existing.busPlate().equalsIgnoreCase(candidate.busPlate())
                    && existing.overlapsWith(candidate)) {
                throw new IllegalStateException(
                        "Conflicto operativo: el bus '"
                        + candidate.busPlate()
                        + "' ya tiene un turno traslapado.");
            }
        }
    }

    private static final class PlannerMemento implements ShiftSnapshot {

        private final String label;
        private final LocalDateTime createdAt;
        private final List<DriverShift> shifts;

        private PlannerMemento(
                String label,
                LocalDateTime createdAt,
                List<DriverShift> shifts) {
            this.label = label;
            this.createdAt = createdAt;
            this.shifts = List.copyOf(shifts);
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        @Override
        public int getShiftCount() {
            return shifts.size();
        }

        private List<DriverShift> shifts() {
            return shifts;
        }
    }

}
