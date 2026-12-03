package co.edu.udistrital.interpreter.model;

/**
 * Resultado tipado e inmutable de evaluar la política activa de un validador
 * sobre un contexto de viaje.
 *
 * @param policy     instantánea de la política evaluada
 * @param context    contexto de viaje evaluado
 * @param authorized resultado booleano de autorización
 */
public record EvaluationResult(
        PolicySnapshot policy,
        TravelContext context,
        boolean authorized) {

    /**
     * Valida que la política y el contexto evaluado no sean nulos.
     *
     * @throws IllegalArgumentException si algún parámetro obligatorio es nulo
     */
    public EvaluationResult {
        if (policy == null) {
            throw new IllegalArgumentException(
                    "La instantánea de política no puede ser nula."
            );
        }
        if (context == null) {
            throw new IllegalArgumentException(
                    "El contexto de viaje evaluado no puede ser nulo."
            );
        }
    }
}
