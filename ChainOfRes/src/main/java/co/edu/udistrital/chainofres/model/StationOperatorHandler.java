package co.edu.udistrital.chainofres.model;

import java.util.List;

/**
 * Primer eslabón de la cadena: atiende incidencias de severidad menor en
 * estación o las escala al siguiente eslabón.
 */
public class StationOperatorHandler extends IncidentHandler {

    private static final String HANDLER_NAME = "Operador de Estación";
    private static final String ACTION_TEMPLATE =
            "Atención directa en %s para novedad menor (%s): %s";

    @Override
    public IncidentResolution handle(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException(
                    "La incidencia a procesar no puede ser nula.");
        }
        if (canHandle(incident)) {
            String action = ACTION_TEMPLATE.formatted(
                    incident.getLocation(),
                    incident.getCode(),
                    incident.getDescription());
            return new IncidentResolution(
                    incident,
                    true,
                    HANDLER_NAME,
                    action,
                    List.of("%s: atendida".formatted(HANDLER_NAME)));
        }
        if (getNext() == null) {
            return new IncidentResolution(
                    incident,
                    false,
                    null,
                    "Incidencia no atendida: fin de cadena sin eslabón.",
                    List.of("%s: sin siguiente eslabón"
                            .formatted(HANDLER_NAME)));
        }
        IncidentResolution nextRes = getNext().handle(incident);
        nextRes.trace().addFirst("%s: escalada".formatted(HANDLER_NAME));
        return nextRes;
    }

    /**
     * Evalúa si la incidencia corresponde a severidad menor.
     *
     * @param incident incidencia evaluada
     * @return {@code true} si es de severidad menor
     */
    private boolean canHandle(Incident incident) {
        return incident.getSeverity() == IncidentSeverity.MINOR;
    }
}
