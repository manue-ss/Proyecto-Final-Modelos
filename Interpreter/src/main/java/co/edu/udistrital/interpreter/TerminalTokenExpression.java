// Archivo: TerminalTokenExpression.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Expresión terminal interna del módulo (package-private) que evalúa si una condición atómica
 * (zona tarifaria, franja horaria o tipo de día) está activa en el contexto del viaje.
 */
class TerminalTokenExpression implements IAccessExpression {

    static final String OPEN_PAREN = "(";
    static final String CLOSE_PAREN = ")";

    private static final Pattern TOKEN_PATTERN = Pattern.compile("[A-Z0-9_]+");
    private static final Set<String> RESERVED_SYMBOLS = Set.of(
            AndExpression.OPERATOR_AND,
            OrExpression.OPERATOR_OR,
            NotExpression.OPERATOR_NOT,
            OPEN_PAREN,
            CLOSE_PAREN
    );

    private final String token;

    TerminalTokenExpression(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("El token de una expresión terminal no puede ser nulo ni vacío.");
        }
        String normalized = token.trim().toUpperCase(Locale.ROOT);
        if (RESERVED_SYMBOLS.contains(normalized)) {
            throw new IllegalArgumentException(
                    "El operador o símbolo reservado '" + normalized + "' no puede usarse como token terminal."
            );
        }
        if (!TOKEN_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                    "El token terminal '" + normalized + "' contiene caracteres inválidos. Use letras, números y '_'."
            );
        }
        this.token = normalized;
    }

    @Override
    public boolean interpret(TravelContext context) {
        if (context == null) {
            throw new IllegalArgumentException("El contexto de viaje a interpretar no puede ser nulo.");
        }
        return context.hasToken(token);
    }

    @Override
    public String toGrammarString() {
        return token;
    }

    String getToken() {
        return token;
    }
}
