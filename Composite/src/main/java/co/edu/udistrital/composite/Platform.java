package co.edu.udistrital.composite;

import java.util.Locale;

/**
 * Hoja del patron Composite que modela un anden individual con capacidad
 * maxima y ocupacion actual, impidiendo superar su aforo maximo.
 */
public class Platform implements NetworkElement {

    private final String name;
    private final int maxCapacity;
    private int currentOccupancy;

    /**
     * Crea un anden con capacidad maxima y ocupacion inicial dada.
     *
     * @param name            nombre del anden
     * @param maxCapacity     capacidad maxima de pasajeros (mayor que cero)
     * @param initialOccupancy ocupacion inicial (entre 0 y {@code maxCapacity})
     * @throws IllegalArgumentException si el nombre es vacio, la capacidad es
     *                                  menor o igual a cero o la ocupacion es
     *                                  invalida o excede la capacidad
     */
    public Platform(String name, int maxCapacity, int initialOccupancy) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del anden no puede ser nulo o vacio.");
        }
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("La capacidad maxima del anden debe ser mayor que cero.");
        }
        if (initialOccupancy < 0) {
            throw new IllegalArgumentException("La ocupacion inicial no puede ser negativa.");
        }
        if (initialOccupancy > maxCapacity) {
            throw new IllegalArgumentException(
                    "La ocupacion (" + initialOccupancy + ") excede la capacidad maxima (" + maxCapacity + ") del anden."
            );
        }
        this.name = name.trim();
        this.maxCapacity = maxCapacity;
        this.currentOccupancy = initialOccupancy;
    }

    /**
     * Crea un anden vacio con ocupacion inicial en cero.
     *
     * @param name        nombre del anden
     * @param maxCapacity capacidad maxima de pasajeros (mayor que cero)
     * @throws IllegalArgumentException si los parametros son invalidos
     */
    public Platform(String name, int maxCapacity) {
        this(name, maxCapacity, 0);
    }

    /**
     * Registra el ingreso de pasajeros en el anden validando que no se exceda
     * su capacidad maxima.
     *
     * @param passengers cantidad de pasajeros a registrar (mayor que cero)
     * @throws IllegalArgumentException si {@code passengers <= 0} o si la nueva
     *                                  ocupacion supera {@code maxCapacity}
     */
    public void registerPassengers(int passengers) {
        if (passengers <= 0) {
            throw new IllegalArgumentException("La cantidad de pasajeros a registrar debe ser mayor que cero.");
        }
        int updatedOccupancy = this.currentOccupancy + passengers;
        if (updatedOccupancy > this.maxCapacity) {
            throw new IllegalArgumentException(
                    "Registrar " + passengers + " pasajeros excede la capacidad maxima (" + maxCapacity + ") del anden " + name + "."
            );
        }
        this.currentOccupancy = updatedOccupancy;
    }

    /**
     * Registra la salida de pasajeros del anden sin permitir ocupacion
     * negativa.
     *
     * @param passengers cantidad de pasajeros que salen (mayor que cero)
     * @throws IllegalArgumentException si {@code passengers <= 0} o excede la
     *                                  ocupacion actual
     */
    public void releasePassengers(int passengers) {
        if (passengers <= 0) {
            throw new IllegalArgumentException("La cantidad de pasajeros a retirar debe ser mayor que cero.");
        }
        if (passengers > this.currentOccupancy) {
            throw new IllegalArgumentException("No se pueden retirar mas pasajeros que la ocupacion actual del anden.");
        }
        this.currentOccupancy -= passengers;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getCurrentOccupancy() {
        return currentOccupancy;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toRawString() {
        return "Anden: " + name
                + FIELD_DELIMITER + "Ocupacion: " + currentOccupancy + "/" + maxCapacity
                + FIELD_DELIMITER + "Saturacion: " + String.format(Locale.ROOT, "%.1f%%", getSaturationPercentage());
    }
}