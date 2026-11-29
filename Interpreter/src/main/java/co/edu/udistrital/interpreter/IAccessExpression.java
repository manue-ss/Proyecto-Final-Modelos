// Archivo: IAccessExpression.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

/**
 * Expresión abstracta interna del módulo (package-private) para evaluar reglas booleanas
 * de autorización de acceso sobre el contexto de un viaje.
 */
interface IAccessExpression {

    boolean interpret(TravelContext context);

    String toGrammarString();
}
