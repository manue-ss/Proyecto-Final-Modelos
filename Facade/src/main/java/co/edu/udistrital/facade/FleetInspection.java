package co.edu.udistrital.facade;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Subsistema interno encargado de validar la inspeccion preoperacional de las
 * unidades (buses) habilitadas para salir de terminal.
 */
public class FleetInspection {

    private final Set<String> approvedUnits = new HashSet<>();
    private String lastInspectedUnit;

    /**
     * Registra una unidad como aprobada en la inspeccion preoperacional.
     *
     * @param unitId identificador o placa de la unidad
     * @throws IllegalArgumentException si {@code unitId} es nulo o esta en blanco
     */
    public void approveUnit(String unitId) {
        if (unitId == null || unitId.isBlank()) {
            throw new IllegalArgumentException("El identificador de unidad no puede ser nulo o vacio.");
        }
        approvedUnits.add(unitId.trim().toUpperCase(Locale.ROOT));
    }

    /**
     * Valida que la unidad cuente con inspeccion preoperacional vigente.
     *
     * @param unitId identificador o placa de la unidad
     * @return {@code true} si la unidad esta aprobada para operar
     * @throws IllegalArgumentException si {@code unitId} es nulo o esta en blanco
     */
    public boolean verifyPreTripInspection(String unitId) {
        if (unitId == null || unitId.isBlank()) {
            throw new IllegalArgumentException("El identificador de unidad no puede ser nulo o vacio.");
        }
        String normalized = unitId.trim().toUpperCase(Locale.ROOT);
        lastInspectedUnit = normalized;
        return approvedUnits.contains(normalized);
    }

    /**
     * Obtiene la ultima unidad sometida a validacion preoperacional.
     *
     * @return ultimo identificador validado o {@code null} si no se ha validado ninguno
     */
    public String getLastInspectedUnit() {
        return lastInspectedUnit;
    }
}