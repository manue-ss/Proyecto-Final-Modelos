package co.edu.udistrital.chainofres.model;

/**
 * Primer eslabón de la cadena: atiende incidencias de severidad menor en estación.
 */
public class StationOperatorHandler extends IncidentHandler {

    private static final String HANDLER_NAME = "Operador de Estación";

    @Override
    protected boolean canHandle(Incident incident) {
        return incident.getSeverity() == IncidentSeverity.MINOR;
    }

    @Override
    protected String getHandlerName() {
        return HANDLER_NAME;
    }

    @Override
    protected String process(Incident incident) {
        return "Atención directa en " + incident.getLocation()
                + " para novedad menor (" + incident.getCode() + "): "
                + incident.getDescription();
    }
}
