package co.edu.udistrital.interpreter.model;

/**
 * Contrato del analizador sintáctico que convierte reglas booleanas textuales
 * en un árbol sintáctico abstracto de expresiones.
 */
public interface IRuleParser {

    /**
     * Analiza una expresión booleana textual y construye su árbol de
     * interpretación.
     *
     * @param ruleText regla booleana en texto
     *
     * @return raíz del árbol de expresiones
     *
     * @throws IllegalArgumentException si la regla es nula, vacía o tiene
     *                                  errores de sintaxis
     */
    IAccessExpression parse(String ruleText);
}
