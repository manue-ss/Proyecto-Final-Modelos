package co.edu.udistrital.chainofres.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Resultado del procesamiento de una incidencia a través de la cadena de
 * responsabilidad.
 *
 * @param incident    incidencia evaluada
 * @param resolved    indica si algún eslabón atendió la incidencia
 * @param resolvedBy  nombre del nivel que resolvió, o {@code null}
 * @param actionTaken acción operativa ejecutada o motivo de no atención
 * @param trace       recorrido ordenado de eslabones evaluados
 */
public record IncidentResolution(
        Incident incident,
        boolean resolved,
        String resolvedBy,
        String actionTaken,
        List<String> trace) {

    /**
     * Valida la integridad del resultado y crea una copia mutable de la traza
     * para registrar el retorno de la cadena.
     */
    public IncidentResolution {
        if (incident == null) {
            throw new IllegalArgumentException(
                    "La incidencia del resultado no puede ser nula.");
        }
        if (actionTaken == null || actionTaken.isBlank()) {
            throw new IllegalArgumentException(
                    "La acción tomada es obligatoria.");
        }
        if (trace == null) {
            throw new IllegalArgumentException(
                    "La traza de escalamiento no puede ser nula.");
        }
        trace = new ArrayList<>(trace);
    }
}
