package co.edu.udistrital.interpreter.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Validador de estación que interpreta dinámicamente una política booleana
 * sobre viajes registrados o puntuales y administra el registro en memoria.
 */
public class StationValidator implements IStationValidator {

    private final String validatorId;
    private final IRuleParser parser;
    private final Map<String, TravelContext> registeredTrips;
    private PolicySnapshot activePolicy;
    private IAccessExpression activeExpression;

    /**
     * Construye un validador con su identificador, política inicial y
     * analizador sintáctico.
     *
     * @param validatorId       identificador del validador de estación
     * @param initialPolicyName nombre de la política inicial
     * @param initialRuleText   regla booleana inicial en texto
     * @param parser            analizador sintáctico de reglas booleanas
     * @throws IllegalArgumentException si algún parámetro es nulo, vacío o
     *         la regla inicial es inválida
     */
    public StationValidator(
            String validatorId,
            String initialPolicyName,
            String initialRuleText,
            IRuleParser parser) {

        if (validatorId == null || validatorId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El identificador del validador no puede ser nulo ni "
                            + "vacío."
            );
        }
        if (parser == null) {
            throw new IllegalArgumentException(
                    "El analizador sintáctico no puede ser nulo."
            );
        }
        this.validatorId = validatorId.trim();
        this.parser = parser;
        this.registeredTrips = new LinkedHashMap<>();
        applyPolicy(initialPolicyName, initialRuleText);
    }

    @Override
    public PolicySnapshot getActivePolicy() {
        return activePolicy;
    }

    @Override
    public PolicySnapshot updatePolicy(String policyName, String ruleText) {
        return applyPolicy(policyName, ruleText);
    }

    @Override
    public TravelContext registerTrip(
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

        TravelContext context = new TravelContext(
                cardCode, stationName, fareZone, timeSlot, dayType
        );
        if (registeredTrips.containsKey(context.cardCode())) {
            throw new IllegalArgumentException(
                    "Ya existe un viaje registrado con la tarjeta: "
                            + context.cardCode()
            );
        }
        registeredTrips.put(context.cardCode(), context);
        return context;
    }

    @Override
    public List<TravelContext> getRegisteredTrips() {
        return List.copyOf(registeredTrips.values());
    }

    @Override
    public EvaluationResult evaluateRegisteredTrip(String cardCode) {
        if (cardCode == null || cardCode.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El código de tarjeta a consultar no puede ser nulo ni "
                            + "vacío."
            );
        }
        String normalizedCode = cardCode.trim().toUpperCase(Locale.ROOT);
        TravelContext context = registeredTrips.get(normalizedCode);
        if (context == null) {
            throw new IllegalArgumentException(
                    "No existe un viaje registrado con la tarjeta: "
                            + normalizedCode
            );
        }
        return evaluateContext(context);
    }

    @Override
    public List<EvaluationResult> evaluateAllRegisteredTrips() {
        List<EvaluationResult> results = new ArrayList<>(
                registeredTrips.size()
        );
        for (TravelContext context : registeredTrips.values()) {
            results.add(evaluateContext(context));
        }
        return List.copyOf(results);
    }

    @Override
    public EvaluationResult evaluateAdHocTrip(
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

        TravelContext context = new TravelContext(
                cardCode, stationName, fareZone, timeSlot, dayType
        );
        return evaluateContext(context);
    }

    @Override
    public CustomEvaluation evaluateCustomRule(
            String ruleText,
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

        IAccessExpression customExpression = parser.parse(ruleText);
        TravelContext context = new TravelContext(
                cardCode, stationName, fareZone, timeSlot, dayType
        );
        boolean authorized = customExpression.interpret(context);
        return new CustomEvaluation(
                customExpression.toGrammarString(),
                context,
                authorized
        );
    }

    private PolicySnapshot applyPolicy(String policyName, String ruleText) {
        if (policyName == null || policyName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre de la política tarifaria no puede ser nulo ni "
                            + "vacío."
            );
        }
        IAccessExpression parsedExpression = parser.parse(ruleText);
        PolicySnapshot snapshot = new PolicySnapshot(
                validatorId,
                policyName,
                parsedExpression.toGrammarString()
        );
        this.activePolicy = snapshot;
        this.activeExpression = parsedExpression;
        return snapshot;
    }

    private EvaluationResult evaluateContext(TravelContext context) {
        boolean authorized = activeExpression.interpret(context);
        return new EvaluationResult(activePolicy, context, authorized);
    }
}
