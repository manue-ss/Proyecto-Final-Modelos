// Archivo: AndExpression.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

/**
 * Expresión no terminal interna del módulo (package-private) que representa la conjunción
 * lógica en la gramática: {@code <Expression> AND <Expression>}.
 */
class AndExpression implements IAccessExpression {

    static final String OPERATOR_AND = "AND";

    private final IAccessExpression leftExpression;
    private final IAccessExpression rightExpression;

    AndExpression(IAccessExpression leftExpression, IAccessExpression rightExpression) {
        if (leftExpression == null || rightExpression == null) {
            throw new IllegalArgumentException("Los operandos de la expresión AND no pueden ser nulos.");
        }
        this.leftExpression = leftExpression;
        this.rightExpression = rightExpression;
    }

    @Override
    public boolean interpret(TravelContext context) {
        if (context == null) {
            throw new IllegalArgumentException("El contexto de viaje a interpretar no puede ser nulo.");
        }
        return leftExpression.interpret(context) && rightExpression.interpret(context);
    }

    @Override
    public String toGrammarString() {
        return TerminalTokenExpression.OPEN_PAREN
                + leftExpression.toGrammarString()
                + " " + OPERATOR_AND + " "
                + rightExpression.toGrammarString()
                + TerminalTokenExpression.CLOSE_PAREN;
    }

    IAccessExpression getLeftExpression() {
        return leftExpression;
    }

    IAccessExpression getRightExpression() {
        return rightExpression;
    }
}
