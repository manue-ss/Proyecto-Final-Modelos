package co.edu.udistrital.chainofres.model;

/**
 * Segundo eslabón de la cadena: atiende incidencias de severidad media en corredor o línea.
 */
public class LineSupervisorHandler extends IncidentHandler {

    private static final String HANDLER_NAME = "Supervisor de Línea";

    @Override
    protected boolean canHandle(Incident incident) {
        return incident.getSeverity() == IncidentSeverity.MODERATE;
    }

    @Override
    protected String getHandlerName() {
        return HANDLER_NAME;
    }

    @Override
    protected String process(Incident incident) {
        return "Regulación operativa del corredor en " + incident.getLocation()
                + " para novedad media (" + incident.getCode() + "): "
                + incident.getDescription();
    }
}
