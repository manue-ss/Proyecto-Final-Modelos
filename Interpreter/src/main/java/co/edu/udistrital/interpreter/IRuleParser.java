// Archivo: IRuleParser.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

/**
 * Abstracción interna del módulo (package-private) del analizador sintáctico encargado
 * de construir el árbol de expresiones booleanas (AST) desde texto.
 */
interface IRuleParser {

    IAccessExpression parse(String ruleText);
}
