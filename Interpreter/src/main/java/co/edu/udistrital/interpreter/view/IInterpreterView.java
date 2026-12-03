package co.edu.udistrital.interpreter.view;

import co.edu.udistrital.interpreter.model.CustomEvaluation;
import co.edu.udistrital.interpreter.model.EvaluationResult;
import co.edu.udistrital.interpreter.model.PolicySnapshot;
import co.edu.udistrital.interpreter.model.TravelContext;

import java.util.List;

/**
 * Contrato de presentación para mostrar políticas, viajes registrados,
 * dictámenes de evaluación y errores en la interfaz de usuario.
 */
public interface IInterpreterView {

    /**
     * Muestra la política tarifaria activa o recién actualizada.
     *
     * @param policy  instantánea de la política tarifaria
     * @param updated {@code true} si la política acaba de actualizarse
     */
    void showPolicy(PolicySnapshot policy, boolean updated);

    /**
     * Muestra la confirmación y los datos del viaje registrado.
     *
     * @param context contexto de viaje registrado
     */
    void showTripRegistered(TravelContext context);

    /**
     * Muestra el listado completo de viajes registrados o un aviso si no
     * existen registros.
     *
     * @param trips lista de contextos de viaje registrados
     */
    void showRegisteredTrips(List<TravelContext> trips);

    /**
     * Muestra una o varias evaluaciones contra la política del validador.
     *
     * @param results lista de resultados de evaluación
     */
    void showEvaluations(List<EvaluationResult> results);

    /**
     * Muestra el resultado de interpretar una regla booleana personalizada.
     *
     * @param evaluation resultado de la evaluación personalizada
     */
    void showCustomRuleEvaluation(CustomEvaluation evaluation);

    /**
     * Muestra un mensaje de error al usuario.
     *
     * @param errorMessage descripción del error ocurrido
     */
    void showError(String errorMessage);
}
