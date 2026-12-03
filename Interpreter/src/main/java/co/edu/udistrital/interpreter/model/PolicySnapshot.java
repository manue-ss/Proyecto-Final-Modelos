package co.edu.udistrital.interpreter.model;

/**
 * Instantánea inmutable de la política tarifaria configurada en un validador.
 *
 * @param validatorId      identificador del validador
 * @param policyName       nombre descriptivo de la política
 * @param canonicalGrammar representación canónica del árbol de expresiones
 */
public record PolicySnapshot(
        String validatorId,
        String policyName,
        String canonicalGrammar) {

    /**
     * Valida y recorta los campos de la instantánea de política.
     *
     * @throws IllegalArgumentException si algún campo es nulo o vacío
     */
    public PolicySnapshot {
        if (validatorId == null || validatorId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El identificador del validador no puede ser nulo ni "
                            + "vacío."
            );
        }
        if (policyName == null || policyName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre de la política no puede ser nulo ni vacío."
            );
        }
        if (canonicalGrammar == null || canonicalGrammar.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La gramática canónica no puede ser nula ni vacía."
            );
        }
        validatorId = validatorId.trim();
        policyName = policyName.trim();
        canonicalGrammar = canonicalGrammar.trim();
    }
}
