package co.edu.udistrital.chainofres.view;

import co.edu.udistrital.chainofres.model.Incident;
import co.edu.udistrital.chainofres.model.IncidentResolution;
import co.edu.udistrital.io.view.IOut;
import java.util.List;

/**
 * Formateador de presentación en consola que delega la escritura real en
 * {@link IOut}.
 */
public class IncidentConsolePresenter implements IIncidentOutput {

    private final IOut out;

    /**
     * Construye el presentador de consola con la abstracción de salida.
     *
     * @param out abstracción de salida estándar
     *
     * @throws IllegalArgumentException si {@code out} es nulo
     */
    public IncidentConsolePresenter(IOut out) {
        if (out == null) {
            throw new IllegalArgumentException(
                    "La salida IOut no puede ser nula.");
        }
        this.out = out;
    }

    @Override
    public void showResolution(IncidentResolution resolution) {
        if (resolution == null) {
            out.showError("No hay resultado para mostrar.");
            return;
        }
        Incident incident = resolution.incident();
        String status = resolution.resolved() ? "Atendida" : "Sin atención";
        String owner = resolution.resolved()
                ? resolution.resolvedBy()
                : "Ninguno";

        out.showLine("");
        out.showLine("=== Resultado del Escalamiento ===");
        out.showLine("  Código      : " + incident.getCode());
        out.showLine("  Ubicación   : " + incident.getLocation());
        out.showLine("  Descripción : " + incident.getDescription());
        out.showLine("  Severidad   : " + incident.getSeverity().getLevel()
                + " (" + incident.getSeverity().getLabel() + ")");
        out.showLine("  Estado      : " + status);
        out.showLine("  Responsable : " + owner);
        out.showLine("  Acción      : " + resolution.actionTaken());
        out.showLine("   Traza       : "
                + String.join(" -> ", resolution.trace()));
    }

    @Override
    public void showHistory(List<IncidentResolution> history) {
        out.showLine("");
        out.showLine("=== Historial de Incidencias ===");
        
        if (history == null || history.isEmpty()) {
            out.showLine("No se han reportado incidencias en la sesión.");
            return;
        }
        for (int i = 0; i < history.size(); i++) {
            IncidentResolution item = history.get(i);
            Incident inc = item.incident();
            
            String status = item.resolved()
                    ? "Atendida por " + item.resolvedBy()
                    : "Sin atención";
            out.showLine((i + 1) + ". [" + inc.getCode() + "] "
                    + inc.getLocation()
                    + " | Severidad: " + inc.getSeverity().getLabel()
                    + " | " + status);
        }
    }

    @Override
    public void showError(String errorMessage) {
        out.showError(errorMessage);
    }
}
