// Archivo: IStationValidator.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

/**
 * Abstracción interna del módulo (package-private) para el servicio de validación
 * de torniquete que aplica el árbol de expresiones del patrón Interpreter.
 */
interface IStationValidator {

    void updatePolicy(String policyName, IAccessExpression expressionTree);

    boolean validateAccess(TravelContext context);

    String evaluateWithReport(TravelContext context);

    String getActivePolicyName();

    IAccessExpression getActiveExpression();
}
