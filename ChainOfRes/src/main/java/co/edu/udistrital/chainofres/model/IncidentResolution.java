package co.edu.udistrital.chainofres.model;

import java.util.List;

/**
 * Resultado inmutable del procesamiento de una incidencia a través de la cadena de responsabilidad.
 *
 * @param incident    incidencia evaluada
 * @param resolved    indica si algún eslabón atendió la incidencia
 * @param resolvedBy  nombre del nivel que resolvió la incidencia, o {@code null} si no fue atendida
 * @param actionTaken acción operativa ejecutada o motivo de no atención
 * @param trace       recorrido ordenado de eslabones que evaluaron la incidencia
 */
public record IncidentResolution(
        Incident incident,
        boolean resolved,
        String resolvedBy,
        String actionTaken,
        List<String> trace) {

    /**
     * Valida la integridad del resultado y protege la inmutabilidad de la traza.
     */
    public IncidentResolution {
        if (incident == null) {
            throw new IllegalArgumentException("La incidencia del resultado no puede ser nula.");
        }
        if (actionTaken == null || actionTaken.isBlank()) {
            throw new IllegalArgumentException("La acción tomada es obligatoria.");
        }
        if (trace == null) {
            throw new IllegalArgumentException("La traza de escalamiento no puede ser nula.");
        }
        trace = List.copyOf(trace);
    }
}
