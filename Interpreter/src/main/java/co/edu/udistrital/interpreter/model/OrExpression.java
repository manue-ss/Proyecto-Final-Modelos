package co.edu.udistrital.interpreter.model;

/**
 * Expresión no terminal del patrón Interpreter que evalúa la disyunción
 * lógica entre dos subexpresiones.
 */
public class OrExpression implements IAccessExpression {

    private final IAccessExpression leftExpression;
    private final IAccessExpression rightExpression;

    /**
     * Crea un nodo de disyunción lógica con ambos operandos obligatorios.
     *
     * @param leftExpression  subexpresión izquierda
     * @param rightExpression subexpresión derecha
     *
     * @throws IllegalArgumentException si alguno de los operandos es nulo
     */
    public OrExpression(
            IAccessExpression leftExpression,
            IAccessExpression rightExpression) {

        if (leftExpression == null || rightExpression == null) {
            throw new IllegalArgumentException(
                    "Los operandos de la expresión OR no pueden ser nulos."
            );
        }
        this.leftExpression = leftExpression;
        this.rightExpression = rightExpression;
    }

    @Override
    public boolean interpret(TravelContext context) {
        if (context == null) {
            throw new IllegalArgumentException(
                    "El contexto de viaje a interpretar no puede ser nulo."
            );
        }
        return leftExpression.interpret(context)
                || rightExpression.interpret(context);
    }

    @Override
    public String toGrammarString() {
        return RuleToken.OPEN_PAREN
                + leftExpression.toGrammarString()
                + " " + RuleToken.OR + " "
                + rightExpression.toGrammarString()
                + RuleToken.CLOSE_PAREN;
    }
}
