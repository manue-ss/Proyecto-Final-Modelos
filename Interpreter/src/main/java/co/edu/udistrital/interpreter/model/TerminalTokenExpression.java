package co.edu.udistrital.interpreter.model;

/**
 * Expresión terminal del patrón Interpreter que verifica la presencia de una
 * condición atómica en el contexto del viaje.
 */
public class TerminalTokenExpression implements IAccessExpression {

    private final RuleToken token;

    /**
     * Crea una expresión terminal validando que el token cumpla la gramática
     * y no sea un símbolo reservado.
     *
     * @param token identificador de condición atómica
     *
     * @throws IllegalArgumentException si el token es nulo, vacío, reservado o
     *                                  contiene caracteres inválidos
     */
    public TerminalTokenExpression(String token) {
        this.token = new RuleToken(token);
    }

    @Override
    public boolean interpret(TravelContext context) {
        if (context == null) {
            throw new IllegalArgumentException(
                    "El contexto de viaje a interpretar no puede ser nulo."
            );
        }
        return context.hasToken(token);
    }

    @Override
    public String toGrammarString() {
        return token.value();
    }
}
