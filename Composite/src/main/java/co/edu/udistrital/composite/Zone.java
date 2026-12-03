package co.edu.udistrital.composite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Compuesto de nivel superior del patron Composite que representa una zona
 * tarifaria y agrupa estaciones u otros elementos de red, delegando el
 * calculo de aforo y ocupacion recursivamente.
 */
public class Zone implements NetworkElement {

    private final String name;
    private final List<NetworkElement> children = new ArrayList<>();

    /**
     * Crea una zona tarifaria con el nombre indicado.
     *
     * @param name nombre de la zona tarifaria
     * @throws IllegalArgumentException si {@code name} es nulo o esta en blanco
     */
    public Zone(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre de la zona tarifaria no puede ser nulo o vacio.");
        }
        this.name = name.trim();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addChild(NetworkElement child) {
        if (child == null) {
            throw new IllegalArgumentException("No se puede agregar un elemento nulo a la zona tarifaria.");
        }
        children.add(child);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeChild(NetworkElement child) {
        return children.remove(child);
    }

    /**
     * Obtiene una vista inmodificable de los subelementos registrados en la
     * zona tarifaria.
     *
     * @return lista inmodificable de {@link NetworkElement}
     */
    public List<NetworkElement> getChildren() {
        return Collections.unmodifiableList(children);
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
        int total = 0;
        for (NetworkElement child : children) {
            total += child.getMaxCapacity();
        }
        return total;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getCurrentOccupancy() {
        int total = 0;
        for (NetworkElement child : children) {
            total += child.getCurrentOccupancy();
        }
        return total;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toRawString() {
        return "Zona Tarifaria: " + name
                + FIELD_DELIMITER + "Estaciones/Elementos: " + children.size()
                + FIELD_DELIMITER + "Ocupacion: " + getCurrentOccupancy() + "/" + getMaxCapacity()
                + FIELD_DELIMITER + "Saturacion: " + String.format(Locale.ROOT, "%.1f%%", getSaturationPercentage());
    }
}