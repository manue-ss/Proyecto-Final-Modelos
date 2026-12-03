package co.edu.udistrital.interpreter.model;

/**
 * Expresión no terminal del patrón Interpreter que evalúa la negación
 * lógica de una subexpresión.
 */
public class NotExpression implements IAccessExpression {

    private final IAccessExpression targetExpression;

    /**
     * Crea un nodo de negación lógica con el operando obligatorio.
     *
     * @param targetExpression subexpresión a negar
     *
     * @throws IllegalArgumentException si la subexpresión es nula
     */
    public NotExpression(IAccessExpression targetExpression) {
        if (targetExpression == null) {
            throw new IllegalArgumentException(
                    "El operando de la expresión NOT no puede ser nulo."
            );
        }
        this.targetExpression = targetExpression;
    }

    @Override
    public boolean interpret(TravelContext context) {
        if (context == null) {
            throw new IllegalArgumentException(
                    "El contexto de viaje a interpretar no puede ser nulo."
            );
        }
        return !targetExpression.interpret(context);
    }

    @Override
    public String toGrammarString() {
        return RuleToken.OPEN_PAREN
                + RuleToken.NOT + " "
                + targetExpression.toGrammarString()
                + RuleToken.CLOSE_PAREN;
    }
}
