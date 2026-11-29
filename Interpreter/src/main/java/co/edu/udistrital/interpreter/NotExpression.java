// Archivo: NotExpression.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

/**
 * Expresión no terminal interna del módulo (package-private) que representa la negación
 * lógica en la gramática: {@code NOT <Expression>}.
 */
class NotExpression implements IAccessExpression {

    static final String OPERATOR_NOT = "NOT";

    private final IAccessExpression targetExpression;

    NotExpression(IAccessExpression targetExpression) {
        if (targetExpression == null) {
            throw new IllegalArgumentException("El operando de la expresión NOT no puede ser nulo.");
        }
        this.targetExpression = targetExpression;
    }

    @Override
    public boolean interpret(TravelContext context) {
        if (context == null) {
            throw new IllegalArgumentException("El contexto de viaje a interpretar no puede ser nulo.");
        }
        return !targetExpression.interpret(context);
    }

    @Override
    public String toGrammarString() {
        return TerminalTokenExpression.OPEN_PAREN
                + OPERATOR_NOT + " "
                + targetExpression.toGrammarString()
                + TerminalTokenExpression.CLOSE_PAREN;
    }

    IAccessExpression getTargetExpression() {
        return targetExpression;
    }
}
