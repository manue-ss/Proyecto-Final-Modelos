package co.edu.udistrital.iterator.model;

import java.util.Locale;
import java.util.Objects;

/**
 * Entidad de dominio que representa una parada dentro de un corredor de
 * transporte público.
 */
public final class Stop {

    private final String code;
    private final String name;
    private final String zone;
    private final boolean accessiblePmr;

    /**
     * Construye una parada validando sus atributos obligatorios.
     *
     * @param code          código identificador único de la parada
     * @param name          nombre descriptivo de la parada
     * @param zone          zona o sector del corredor al que pertenece
     * @param accessiblePmr indica si cuenta con accesibilidad para personas con
     *                      movilidad reducida
     *
     * @throws IllegalArgumentException si el código, nombre o zona son nulos o
     *                                  están en blanco
     */
    public Stop(String code, String name, String zone, boolean accessiblePmr) {
        this.code = requireNonBlank(
                code,
                "El código de la parada no puede ser nulo ni estar vacío.");
        this.name = requireNonBlank(
                name,
                "El nombre de la parada no puede ser nulo ni estar vacío.");
        this.zone = requireNonBlank(
                zone,
                "La zona de la parada no puede ser nula ni estar vacía.");
        this.accessiblePmr = accessiblePmr;
    }

    private static String requireNonBlank(String value, String errorMessage) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return value.strip();
    }

    /**
     * Retorna el código identificador de la parada.
     *
     * @return código de la parada
     */
    public String getCode() {
        return code;
    }

    /**
     * Retorna el nombre de la parada.
     *
     * @return nombre de la parada
     */
    public String getName() {
        return name;
    }

    /**
     * Retorna la zona o sector donde se ubica la parada.
     *
     * @return zona de la parada
     */
    public String getZone() {
        return zone;
    }

    /**
     * Indica si la parada es accesible para personas con movilidad reducida
     * (PMR).
     *
     * @return {@code true} si es accesible PMR; {@code false} en caso contrario
     */
    public boolean isAccessiblePmr() {
        return accessiblePmr;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Stop stop)) {
            return false;
        }
        return code.equalsIgnoreCase(stop.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code.toUpperCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return "Stop{code='%s', name='%s', zone='%s', accessiblePmr=%s}"
                .formatted(code, name, zone, accessiblePmr);
    }
}
