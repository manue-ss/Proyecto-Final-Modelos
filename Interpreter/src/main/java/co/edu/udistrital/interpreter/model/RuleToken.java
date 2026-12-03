package co.edu.udistrital.interpreter.model;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Token terminal normalizado de la gramática booleana. Concentra los
 * símbolos reservados y la validación léxica en un único lugar.
 *
 * @param value identificador normalizado en mayúsculas
 */
record RuleToken(String value) {

    static final String AND = "AND";
    static final String OR = "OR";
    static final String NOT = "NOT";
    static final String OPEN_PAREN = "(";
    static final String CLOSE_PAREN = ")";
    static final char OPEN_PAREN_CHAR = '(';
    static final char CLOSE_PAREN_CHAR = ')';

    private static final Pattern TOKEN_PATTERN = Pattern.compile("[A-Z0-9_]+");
    private static final Set<String> RESERVED_SYMBOLS = Set.of(
            AND, OR, NOT, OPEN_PAREN, CLOSE_PAREN
    );

    RuleToken {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El token no puede ser nulo ni vacío."
            );
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (RESERVED_SYMBOLS.contains(normalized)) {
            throw new IllegalArgumentException(
                    "El operador o símbolo reservado '" + normalized
                            + "' no puede usarse como token."
            );
        }
        if (!TOKEN_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                    "El token '" + normalized + "' contiene caracteres "
                            + "inválidos. Use letras, números y '_'."
            );
        }
        value = normalized;
    }
}
