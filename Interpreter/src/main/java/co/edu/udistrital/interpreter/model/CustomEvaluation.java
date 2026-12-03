package co.edu.udistrital.interpreter.model;

/**
 * Resultado tipado e inmutable de interpretar una regla booleana libre sobre
 * un contexto de viaje sin alterar la política activa del validador.
 *
 * @param canonicalGrammar gramática canónica del árbol interpretado
 * @param context          contexto de viaje evaluado
 * @param authorized       resultado booleano de autorización
 */
public record CustomEvaluation(
        String canonicalGrammar,
        TravelContext context,
        boolean authorized) {

    /**
     * Valida que la gramática y el contexto no sean nulos ni vacíos.
     *
     * @throws IllegalArgumentException si algún parámetro obligatorio es nulo
     *         o vacío
     */
    public CustomEvaluation {
        if (canonicalGrammar == null || canonicalGrammar.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La gramática canónica no puede ser nula ni vacía."
            );
        }
        if (context == null) {
            throw new IllegalArgumentException(
                    "El contexto de viaje evaluado no puede ser nulo."
            );
        }
        canonicalGrammar = canonicalGrammar.trim();
    }
}
