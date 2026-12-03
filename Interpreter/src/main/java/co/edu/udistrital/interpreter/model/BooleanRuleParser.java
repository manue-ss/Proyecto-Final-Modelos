package co.edu.udistrital.interpreter.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Analizador sintáctico por descenso recursivo que transforma reglas booleanas
 * textuales en un árbol de expresiones respetando precedencia y paréntesis.
 */
public class BooleanRuleParser implements IRuleParser {

    /**
     * Crea una instancia del analizador sintáctico de reglas booleanas.
     */
    public BooleanRuleParser() {
    }

    @Override
    public IAccessExpression parse(String ruleText) {
        if (ruleText == null || ruleText.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La regla tarifaria no puede ser nula ni vacía."
            );
        }

        List<String> tokens = tokenize(ruleText);
        int[] cursor = {0};
        IAccessExpression root = parseOrExpression(tokens, cursor);

        if (cursor[0] < tokens.size()) {
            throw new IllegalArgumentException(
                    "Error de sintaxis en la regla: token inesperado '"
                    + tokens.get(cursor[0]) + "'."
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
            } else if (ch == RuleToken.OPEN_PAREN_CHAR) {
                flushToken(currentToken, tokens);
                tokens.add(RuleToken.OPEN_PAREN);
            } else if (ch == RuleToken.CLOSE_PAREN_CHAR) {
                flushToken(currentToken, tokens);
                tokens.add(RuleToken.CLOSE_PAREN);
            } else {
                currentToken.append(ch);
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

    private IAccessExpression parseOrExpression(
            List<String> tokens,
            int[] cursor) {

        IAccessExpression left = parseAndExpression(tokens, cursor);
        while (cursor[0] < tokens.size()
                && RuleToken.OR.equals(tokens.get(cursor[0]))) {
            cursor[0]++;
            if (cursor[0] >= tokens.size()) {
                throw new IllegalArgumentException(
                        "Error de sintaxis: falta operando derecho después "
                        + "del operador '" + RuleToken.OR + "'."
                );
            }
            IAccessExpression right = parseAndExpression(tokens, cursor);
            left = new OrExpression(left, right);
        }
        return left;
    }

    private IAccessExpression parseAndExpression(
            List<String> tokens,
            int[] cursor) {

        IAccessExpression left = parseNotExpression(tokens, cursor);
        while (cursor[0] < tokens.size()
                && RuleToken.AND.equals(tokens.get(cursor[0]))) {
            cursor[0]++;
            if (cursor[0] >= tokens.size()) {
                throw new IllegalArgumentException(
                        "Error de sintaxis: falta operando derecho después "
                        + "del operador '" + RuleToken.AND + "'."
                );
            }
            IAccessExpression right = parseNotExpression(tokens, cursor);
            left = new AndExpression(left, right);
        }
        return left;
    }

    private IAccessExpression parseNotExpression(
            List<String> tokens,
            int[] cursor) {

        if (cursor[0] < tokens.size()
                && RuleToken.NOT.equals(tokens.get(cursor[0]))) {
            cursor[0]++;
            if (cursor[0] >= tokens.size()) {
                throw new IllegalArgumentException(
                        "Error de sintaxis: falta operando después del "
                        + "operador '" + RuleToken.NOT + "'."
                );
            }
            return new NotExpression(parseNotExpression(tokens, cursor));
        }
        return parsePrimaryExpression(tokens, cursor);
    }

    private IAccessExpression parsePrimaryExpression(
            List<String> tokens,
            int[] cursor) {

        if (cursor[0] >= tokens.size()) {
            throw new IllegalArgumentException(
                    "Error de sintaxis: se esperaba un token o subexpresión."
            );
        }
        String token = tokens.get(cursor[0]);
        if (RuleToken.OPEN_PAREN.equals(token)) {
            cursor[0]++;
            if (cursor[0] < tokens.size()
                    && RuleToken.CLOSE_PAREN.equals(
                            tokens.get(cursor[0]))) {
                throw new IllegalArgumentException(
                        "Error de sintaxis: los paréntesis vacíos '"
                        + RuleToken.OPEN_PAREN
                        + RuleToken.CLOSE_PAREN
                        + "' no son válidos."
                );
            }
            IAccessExpression inside = parseOrExpression(tokens, cursor);
            if (cursor[0] >= tokens.size()
                    || !RuleToken.CLOSE_PAREN.equals(
                            tokens.get(cursor[0]))) {
                throw new IllegalArgumentException(
                        "Error de sintaxis: falta paréntesis de cierre '"
                        + RuleToken.CLOSE_PAREN + "'."
                );
            }
            cursor[0]++;
            return inside;
        }
        if (RuleToken.CLOSE_PAREN.equals(token)) {
            throw new IllegalArgumentException(
                    "Error de sintaxis: paréntesis de cierre '"
                    + RuleToken.CLOSE_PAREN + "' inesperado."
            );
        }
        if (RuleToken.AND.equals(token) || RuleToken.OR.equals(token)) {
            throw new IllegalArgumentException(
                    "Error de sintaxis: el operador binario '" + token
                    + "' requiere un operando izquierdo."
            );
        }
        cursor[0]++;
        return new TerminalTokenExpression(token);
    }
}
