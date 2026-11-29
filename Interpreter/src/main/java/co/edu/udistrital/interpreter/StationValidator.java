// Archivo: StationValidator.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

/**
 * Entidad interna de dominio (package-private) que representa el validador de acceso
 * de una estación y retorna reportes crudos delimitados por el carácter de corte de línea.
 */
class StationValidator implements IStationValidator {

    static final String DECISION_AUTHORIZED = "ACCESO AUTORIZADO (Torniquete Liberado)";
    static final String DECISION_DENIED = "ACCESO DENEGADO (Torniquete Bloqueado)";

    private final String validatorId;
    private String activePolicyName;
    private IAccessExpression activeExpression;

    StationValidator(String validatorId, String initialPolicy, IAccessExpression initialRuleTree) {
        if (validatorId == null || validatorId.trim().isEmpty()) {
            throw new IllegalArgumentException("El identificador del validador no puede ser nulo ni vacío.");
        }
        this.validatorId = validatorId.trim();
        updatePolicy(initialPolicy, initialRuleTree);
    }

    @Override
    public final void updatePolicy(String policyName, IAccessExpression expressionTree) {
        if (policyName == null || policyName.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la política tarifaria no puede ser nulo ni vacío.");
        }
        if (expressionTree == null) {
            throw new IllegalArgumentException("El árbol de expresión de la regla no puede ser nulo.");
        }
        this.activePolicyName = policyName.trim();
        this.activeExpression = expressionTree;
    }

    @Override
    public boolean validateAccess(TravelContext context) {
        if (context == null) {
            throw new IllegalArgumentException("El contexto de viaje a validar no puede ser nulo.");
        }
        return activeExpression.interpret(context);
    }

    @Override
    public String evaluateWithReport(TravelContext context) {
        boolean authorized = validateAccess(context);
        String decision = authorized ? DECISION_AUTHORIZED : DECISION_DENIED;
        String delimiter = TravelContext.LINE_DELIMITER;

        return "Validador: " + validatorId
                + delimiter + "Política Activa: " + activePolicyName
                + delimiter + "Árbol AST Evaluado: " + activeExpression.toGrammarString()
                + delimiter + "Dictamen Final: " + decision;
    }

    String getValidatorId() {
        return validatorId;
    }

    @Override
    public String getActivePolicyName() {
        return activePolicyName;
    }

    @Override
    public IAccessExpression getActiveExpression() {
        return activeExpression;
    }

    @Override
    public String toString() {
        String delimiter = TravelContext.LINE_DELIMITER;
        return "Validador: " + validatorId
                + delimiter + "Nombre de Política: " + activePolicyName
                + delimiter + "Gramática Canónica: " + activeExpression.toGrammarString();
    }
}
