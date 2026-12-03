package co.edu.udistrital.interpreter.model;

/**
 * Contrato de expresión abstracta del patrón Interpreter para evaluar reglas
 * booleanas sobre el contexto de un viaje.
 */
public interface IAccessExpression {

    /**
     * Evalúa la expresión booleana frente al contexto del viaje.
     *
     * @param context contexto del viaje con sus tokens activos
     * @return {@code true} si la regla autoriza el acceso
     */
    boolean interpret(TravelContext context);

    /**
     * Genera la representación canónica del árbol sintáctico de la
     * expresión.
     *
     * @return cadena gramatical canónica
     */
    String toGrammarString();
}
