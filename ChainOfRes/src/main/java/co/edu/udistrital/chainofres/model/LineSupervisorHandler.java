package co.edu.udistrital.chainofres.model;

import java.util.List;

/**
 * Segundo eslabón de la cadena: atiende incidencias de severidad media en
 * corredor o línea, o las escala al siguiente eslabón.
 */
public class LineSupervisorHandler extends IncidentHandler {

    private static final String HANDLER_NAME = "Supervisor de Línea";
    private static final String ACTION_TEMPLATE = """
            Regulación operativa del corredor \
            en %s para novedad media (%s): %s""";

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
     * Evalúa si la incidencia corresponde a severidad media.
     *
     * @param incident incidencia evaluada
     * @return {@code true} si es de severidad media
     */
    private boolean canHandle(Incident incident) {
        return incident.getSeverity() == IncidentSeverity.MODERATE;
    }
}
