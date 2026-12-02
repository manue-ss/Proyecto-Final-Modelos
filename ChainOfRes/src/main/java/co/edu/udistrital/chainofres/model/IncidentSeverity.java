package co.edu.udistrital.chainofres.model;

/**
 * Niveles de severidad para incidencias operativas en el sistema de transporte
 * público.
 */
public enum IncidentSeverity {

    MINOR(1, "Menor"),
    MODERATE(2, "Media"),
    CRITICAL(3, "Crítica");

    private static final int MIN_LEVEL = 1;
    private static final int MAX_LEVEL = 3;

    private final int level;
    private final String label;

    /**
     * Construye una constante de severidad con su nivel numérico y etiqueta.
     *
     * @param level nivel numérico de severidad
     * @param label etiqueta descriptiva en español
     */
    IncidentSeverity(int level, String label) {
        this.level = level;
        this.label = label;
    }

    /**
     * Obtiene el nivel numérico asociado a la severidad.
     *
     * @return nivel numérico entre 1 y 3
     */
    public int getLevel() {
        return level;
    }

    /**
     * Obtiene la etiqueta descriptiva en español de la severidad.
     *
     * @return etiqueta de severidad
     */
    public String getLabel() {
        return label;
    }

    /**
     * Convierte un nivel numérico en su constante {@link IncidentSeverity}.
     *
     * @param level nivel numérico (1 = Menor, 2 = Media, 3 = Crítica)
     *
     * @return severidad correspondiente al nivel indicado
     *
     * @throws IllegalArgumentException si el nivel está fuera de rango
     */
    public static IncidentSeverity fromLevel(int level) {
        for (IncidentSeverity severity : values()) {
            if (severity.level == level) {
                return severity;
            }
        }
        throw new IllegalArgumentException(
                "Nivel de severidad fuera de rango (" + level
                + "). Debe estar entre " + MIN_LEVEL
                + " y " + MAX_LEVEL + ".");
    }
}
