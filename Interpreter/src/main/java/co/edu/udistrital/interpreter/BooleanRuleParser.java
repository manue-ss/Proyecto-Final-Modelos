// Archivo: BooleanRuleParser.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Analizador sintáctico interno del módulo (package-private) por descenso recursivo en O(n)
 * que transforma reglas textuales en un árbol de expresiones booleanas (AST).
 */
class BooleanRuleParser implements IRuleParser {

    private static final char OPEN_PAREN_CHAR = TerminalTokenExpression.OPEN_PAREN.charAt(0);
    private static final char CLOSE_PAREN_CHAR = TerminalTokenExpression.CLOSE_PAREN.charAt(0);

    @Override
    public IAccessExpression parse(String ruleText) {
        if (ruleText == null || ruleText.trim().isEmpty()) {
            throw new IllegalArgumentException("La regla tarifaria no puede ser nula ni vacía.");
        }
        List<String> tokens = tokenize(ruleText);
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("La regla tarifaria no contiene tokens válidos.");
        }

        int[] cursor = {0};
        IAccessExpression root = parseOrExpression(tokens, cursor);

        if (cursor[0] < tokens.size()) {
            throw new IllegalArgumentException(
                    "Error de sintaxis en la regla: token inesperado '" + tokens.get(cursor[0]) + "'."
            );
        }
        return root;
    }

    private List<String> tokenize(String ruleText) {
        List<String> tokens = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();

        for (int i = 0, len = ruleText.length(); i < len; i++) {
            char ch = ruleText.charAt(i);
            if (Character.isWhitespace(ch)) {
                flushToken(currentToken, tokens);
            } else if (ch == OPEN_PAREN_CHAR) {
                flushToken(currentToken, tokens);
                tokens.add(TerminalTokenExpression.OPEN_PAREN);
            } else if (ch == CLOSE_PAREN_CHAR) {
                flushToken(currentToken, tokens);
                tokens.add(TerminalTokenExpression.CLOSE_PAREN);
            } else {
                currentToken.append(Character.toUpperCase(ch));
            }
        }
        flushToken(currentToken, tokens);
        return tokens;
    }

    private void flushToken(StringBuilder currentToken, List<String> tokens) {
        if (currentToken.length() > 0) {
            tokens.add(currentToken.toString().toUpperCase(Locale.ROOT));
            currentToken.setLength(0);
        }
    }

    private IAccessExpression parseOrExpression(List<String> tokens, int[] cursor) {
        IAccessExpression left = parseAndExpression(tokens, cursor);
        while (cursor[0] < tokens.size() && OrExpression.OPERATOR_OR.equals(tokens.get(cursor[0]))) {
            cursor[0]++;
            if (cursor[0] >= tokens.size()) {
                throw new IllegalArgumentException(
                        "Error de sintaxis: falta operando derecho después del operador '"
                                + OrExpression.OPERATOR_OR + "'.");
            }
            IAccessExpression right = parseAndExpression(tokens, cursor);
            left = new OrExpression(left, right);
        }
        return left;
    }

    private IAccessExpression parseAndExpression(List<String> tokens, int[] cursor) {
        IAccessExpression left = parseNotExpression(tokens, cursor);
        while (cursor[0] < tokens.size() && AndExpression.OPERATOR_AND.equals(tokens.get(cursor[0]))) {
            cursor[0]++;
            if (cursor[0] >= tokens.size()) {
                throw new IllegalArgumentException(
                        "Error de sintaxis: falta operando derecho después del operador '"
                                + AndExpression.OPERATOR_AND + "'.");
            }
            IAccessExpression right = parseNotExpression(tokens, cursor);
            left = new AndExpression(left, right);
        }
        return left;
    }

    private IAccessExpression parseNotExpression(List<String> tokens, int[] cursor) {
        if (cursor[0] < tokens.size() && NotExpression.OPERATOR_NOT.equals(tokens.get(cursor[0]))) {
            cursor[0]++;
            if (cursor[0] >= tokens.size()) {
                throw new IllegalArgumentException(
                        "Error de sintaxis: falta operando después del operador '"
                                + NotExpression.OPERATOR_NOT + "'.");
            }
            return new NotExpression(parseNotExpression(tokens, cursor));
        }
        return parsePrimaryExpression(tokens, cursor);
    }

    private IAccessExpression parsePrimaryExpression(List<String> tokens, int[] cursor) {
        if (cursor[0] >= tokens.size()) {
            throw new IllegalArgumentException("Error de sintaxis: se esperaba un token o subexpresión.");
        }
        String token = tokens.get(cursor[0]);
        if (TerminalTokenExpression.OPEN_PAREN.equals(token)) {
            cursor[0]++;
            if (cursor[0] < tokens.size() && TerminalTokenExpression.CLOSE_PAREN.equals(tokens.get(cursor[0]))) {
                throw new IllegalArgumentException(
                        "Error de sintaxis: los paréntesis vacíos '"
                                + TerminalTokenExpression.OPEN_PAREN + TerminalTokenExpression.CLOSE_PAREN
                                + "' no son válidos.");
            }
            IAccessExpression inside = parseOrExpression(tokens, cursor);
            if (cursor[0] >= tokens.size() || !TerminalTokenExpression.CLOSE_PAREN.equals(tokens.get(cursor[0]))) {
                throw new IllegalArgumentException(
                        "Error de sintaxis: falta paréntesis de cierre '"
                                + TerminalTokenExpression.CLOSE_PAREN + "'.");
            }
            cursor[0]++;
            return inside;
        }
        if (TerminalTokenExpression.CLOSE_PAREN.equals(token)) {
            throw new IllegalArgumentException(
                    "Error de sintaxis: paréntesis de cierre '"
                            + TerminalTokenExpression.CLOSE_PAREN + "' inesperado.");
        }
        if (AndExpression.OPERATOR_AND.equals(token) || OrExpression.OPERATOR_OR.equals(token)) {
            throw new IllegalArgumentException(
                    "Error de sintaxis: el operador binario '" + token + "' requiere un operando izquierdo."
            );
        }
        cursor[0]++;
        return new TerminalTokenExpression(token);
    }
}
