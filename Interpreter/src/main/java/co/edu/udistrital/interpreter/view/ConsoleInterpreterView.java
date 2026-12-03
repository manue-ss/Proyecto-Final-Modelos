package co.edu.udistrital.interpreter.view;

import co.edu.udistrital.interpreter.model.CustomEvaluation;
import co.edu.udistrital.interpreter.model.EvaluationResult;
import co.edu.udistrital.interpreter.model.PolicySnapshot;
import co.edu.udistrital.interpreter.model.TravelContext;
import co.edu.udistrital.io.view.IOut;

import java.util.List;

/**
 * Implementación de vista por consola encargada de los textos en español y el
 * formato de salida, delegando la escritura real en {@link IOut}.
 */
public class ConsoleInterpreterView implements IInterpreterView {

    private static final String SEPARATOR
            = "-------------------------------------------------------";
    private static final String DECISION_AUTHORIZED
            = "ACCESO AUTORIZADO (Torniquete Liberado)";
    private static final String DECISION_DENIED
            = "ACCESO DENEGADO (Torniquete Bloqueado)";

    private final IOut out;

    /**
     * Construye la vista de consola inyectando la abstracción de salida.
     *
     * @param out abstracción de salida de texto y errores
     *
     * @throws IllegalArgumentException si la salida inyectada es nula
     */
    public ConsoleInterpreterView(IOut out) {
        if (out == null) {
            throw new IllegalArgumentException(
                    "La abstracción de salida no puede ser nula."
            );
        }
        this.out = out;
    }

    @Override
    public void showPolicy(PolicySnapshot policy, boolean updated) {
        String header = updated
                ? "[POLÍTICA ACTUALIZADA]"
                : "[POLÍTICA TARIFARIA ACTIVA]";
        out.showLine(SEPARATOR);
        out.showLine(header);
        out.showLine("  Validador           : " + policy.validatorId());
        out.showLine("  Nombre de Política  : " + policy.policyName());
        out.showLine("  Gramática Canónica  : " + policy.canonicalGrammar());
        out.showLine(SEPARATOR);
    }

    @Override
    public void showTripRegistered(TravelContext context) {
        out.showLine(SEPARATOR);
        out.showLine("[VIAJE REGISTRADO]");
        showTripFields(context);
        out.showLine(SEPARATOR);
    }

    @Override
    public void showRegisteredTrips(List<TravelContext> trips) {
        if (trips == null || trips.isEmpty()) {
            showEmptyRegistry();
            return;
        }
        out.showLine(SEPARATOR);
        out.showLine("[VIAJES REGISTRADOS: " + trips.size() + "]");
        for (TravelContext context : trips) {
            out.showLine(
                    "  - Tarjeta: " + context.cardCode()
                    + " | Estación: " + context.stationName()
                    + " | Zona: " + context.fareZone()
                    + " | Franja: " + context.timeSlot()
                    + " | Día: " + context.dayType()
            );
        }
        out.showLine(SEPARATOR);
    }

    @Override
    public void showEvaluations(List<EvaluationResult> results) {
        if (results == null || results.isEmpty()) {
            showEmptyRegistry();
            return;
        }
        for (EvaluationResult result : results) {
            PolicySnapshot policy = result.policy();
            out.showLine(SEPARATOR);
            out.showLine("[CONTEXTO DEL VIAJE]");
            showTripFields(result.context());
            out.showLine("[RESULTADO DE INTERPRETACIÓN]");
            out.showLine("  Validador           : " + policy.validatorId());
            out.showLine("  Política Activa     : " + policy.policyName());
            out.showLine(
                    "  Árbol AST Evaluado  : " + policy.canonicalGrammar()
            );
            out.showLine(
                    "  Dictamen Final      : "
                    + formatDecision(result.authorized())
            );
            out.showLine(SEPARATOR);
        }
    }

    @Override
    public void showCustomRuleEvaluation(CustomEvaluation evaluation) {
        out.showLine(SEPARATOR);
        out.showLine("[CONTEXTO DEL VIAJE]");
        showTripFields(evaluation.context());
        out.showLine("[EVALUACIÓN DE REGLA PERSONALIZADA]");
        out.showLine(
                "  Árbol AST Evaluado  : " + evaluation.canonicalGrammar()
        );
        out.showLine(
                "  Dictamen Final      : "
                + formatDecision(evaluation.authorized())
        );
        out.showLine(SEPARATOR);
    }

    @Override
    public void showError(String errorMessage) {
        out.showError(errorMessage);
    }

    private void showEmptyRegistry() {
        out.showLine(SEPARATOR);
        out.showLine("No hay viajes registrados en el sistema.");
        out.showLine(SEPARATOR);
    }

    private void showTripFields(TravelContext context) {
        out.showLine("  Tarjeta             : " + context.cardCode());
        out.showLine("  Estación            : " + context.stationName());
        out.showLine("  Zona Tarifaria      : " + context.fareZone());
        out.showLine("  Franja Horaria      : " + context.timeSlot());
        out.showLine("  Tipo de Día         : " + context.dayType());
    }

    private String formatDecision(boolean authorized) {
        return authorized ? DECISION_AUTHORIZED : DECISION_DENIED;
    }
}
