package co.edu.udistrital.chainofres.model;

/**
 * Tercer eslabón de la cadena: atiende incidencias críticas de tronco o red completa.
 */
public class ControlCenterHandler extends IncidentHandler {

    private static final String HANDLER_NAME = "Centro de Control";

    @Override
    protected boolean canHandle(Incident incident) {
        return incident.getSeverity() == IncidentSeverity.CRITICAL;
    }

    @Override
    protected String getHandlerName() {
        return HANDLER_NAME;
    }

    @Override
    protected String process(Incident incident) {
        return "Activación de protocolo de emergencia y desvío troncal en " + incident.getLocation()
                + " para novedad crítica (" + incident.getCode() + "): "
                + incident.getDescription();
    }
}
