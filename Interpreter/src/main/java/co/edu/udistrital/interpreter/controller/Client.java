package co.edu.udistrital.interpreter.controller;

import co.edu.udistrital.interpreter.model.CustomEvaluation;
import co.edu.udistrital.interpreter.model.EvaluationResult;
import co.edu.udistrital.interpreter.model.IStationValidator;
import co.edu.udistrital.interpreter.model.PolicySnapshot;
import co.edu.udistrital.interpreter.model.TravelContext;
import co.edu.udistrital.interpreter.view.IInterpreterView;

import java.util.List;

/**
 * Controlador de caja negra que coordina los casos de uso del módulo
 * Interpreter entre el validador del dominio y la vista.
 */
public class Client {

    private final IStationValidator validator;
    private final IInterpreterView view;

    /**
     * Construye el controlador inyectando las abstracciones del validador y de
     * presentación.
     *
     * @param validator servicio validador de estación
     * @param view      abstracción de presentación de resultados y errores
     *
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public Client(IStationValidator validator, IInterpreterView view) {
        if (validator == null || view == null) {
            throw new IllegalArgumentException(
                    "Las dependencias inyectadas en Client no pueden ser nulas."
            );
        }
        this.validator = validator;
        this.view = view;
    }

    /**
     * Consulta la política tarifaria activa en el validador y la envía a la
     * vista.
     */
    public void showActivePolicy() {
        execute(() -> {
            PolicySnapshot snapshot = validator.getActivePolicy();
            view.showPolicy(snapshot, false);
        });
    }

    /**
     * Actualiza la política activa del validador a partir de una regla
     * textual.
     *
     * @param policyName nombre descriptivo de la política
     * @param ruleText   regla booleana en texto
     */
    public void updatePolicy(String policyName, String ruleText) {
        execute(() -> {
            PolicySnapshot updated = validator.updatePolicy(
                    policyName, ruleText
            );
            view.showPolicy(updated, true);
        });
    }

    /**
     * Registra un nuevo contexto de viaje en el validador.
     *
     * @param cardCode    código de la tarjeta del pasajero
     * @param stationName nombre de la estación
     * @param fareZone    zona tarifaria
     * @param timeSlot    franja horaria
     * @param dayType     tipo de día
     */
    public void registerTrip(
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

        execute(() -> {
            TravelContext registered = validator.registerTrip(
                    cardCode, stationName, fareZone, timeSlot, dayType
            );
            view.showTripRegistered(registered);
        });
    }

    /**
     * Evalúa un viaje previamente registrado frente a la política activa del
     * validador.
     *
     * @param cardCode código de la tarjeta registrada
     */
    public void validateRegisteredTrip(String cardCode) {
        execute(() -> {
            EvaluationResult result = validator.evaluateRegisteredTrip(
                    cardCode
            );
            view.showEvaluations(List.of(result));
        });
    }

    /**
     * Evalúa todos los viajes registrados frente a la política activa.
     */
    public void validateAllRegisteredTrips() {
        execute(() -> view.showEvaluations(
                validator.evaluateAllRegisteredTrips()
        ));
    }

    /**
     * Evalúa un viaje puntual frente a la política activa sin almacenarlo.
     *
     * @param cardCode    código de la tarjeta del pasajero
     * @param stationName nombre de la estación
     * @param fareZone    zona tarifaria
     * @param timeSlot    franja horaria
     * @param dayType     tipo de día
     */
    public void validateAdHocTrip(
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

        execute(() -> {
            EvaluationResult result = validator.evaluateAdHocTrip(
                    cardCode, stationName, fareZone, timeSlot, dayType
            );
            view.showEvaluations(List.of(result));
        });
    }

    /**
     * Interpreta una regla booleana libre sobre los datos de un viaje sin
     * alterar la política activa.
     *
     * @param ruleText    expresión booleana a interpretar
     * @param cardCode    código de la tarjeta del pasajero
     * @param stationName nombre de la estación
     * @param fareZone    zona tarifaria
     * @param timeSlot    franja horaria
     * @param dayType     tipo de día
     */
    public void interpretCustomRule(
            String ruleText,
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

        execute(() -> {
            CustomEvaluation evaluation = validator.evaluateCustomRule(
                    ruleText,
                    cardCode,
                    stationName,
                    fareZone,
                    timeSlot,
                    dayType
            );
            view.showCustomRuleEvaluation(evaluation);
        });
    }

    /**
     * Lista todos los contextos de viaje almacenados en el validador.
     */
    public void listRegisteredTrips() {
        execute(() -> view.showRegisteredTrips(validator.getRegisteredTrips()));
    }

    private void execute(Runnable action) {
        try {
            action.run();
        }
        catch (IllegalArgumentException | IllegalStateException e) {
            view.showError(e.getMessage());
        }
    }
}
