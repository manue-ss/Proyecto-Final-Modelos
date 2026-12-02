package co.edu.udistrital.chainofres.model;

/**
 * Representa una incidencia operativa reportada en una estación o ruta del
 * sistema de transporte. Actúa como la solicitud (Request) que recorre la
 * cadena de responsabilidad.
 */
public class Incident {

    private final String code;
    private final String location;
    private final String description;
    private final IncidentSeverity severity;

    /**
     * Crea una incidencia operativa validando todos sus invariantes.
     *
     * @param code        código identificador de la incidencia
     * @param location    estación, troncal o ruta donde ocurre el evento
     * @param description descripción breve de la novedad operativa
     * @param severity    nivel de severidad tipado
     * @throws IllegalArgumentException si algún campo obligatorio es inválido
     */
    public Incident(
            String code,
            String location,
            String description,
            IncidentSeverity severity) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "El código de la incidencia es obligatorio.");
        }
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException(
                    "La estación o ruta de la incidencia es obligatoria.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "La descripción de la incidencia es obligatoria.");
        }
        if (severity == null) {
            throw new IllegalArgumentException(
                    "La severidad de la incidencia no puede ser nula.");
        }
        this.code = code.trim();
        this.location = location.trim();
        this.description = description.trim();
        this.severity = severity;
    }

    /**
     * Crea una incidencia operativa a partir de un nivel numérico.
     *
     * @param code          código identificador de la incidencia
     * @param location      estación, troncal o ruta donde ocurre el evento
     * @param description   descripción breve de la novedad operativa
     * @param severityLevel nivel numérico de severidad (1 a 3)
     * @throws IllegalArgumentException si algún campo o nivel es inválido
     */
    public Incident(
            String code,
            String location,
            String description,
            int severityLevel) {
        this(code, location, description,
                IncidentSeverity.fromLevel(severityLevel));
    }

    /**
     * Obtiene el código identificador de la incidencia.
     *
     * @return código de la incidencia
     */
    public String getCode() {
        return code;
    }

    /**
     * Obtiene la estación, troncal o ruta asociada a la incidencia.
     *
     * @return ubicación del incidente
     */
    public String getLocation() {
        return location;
    }

    /**
     * Obtiene la descripción breve de la novedad operativa.
     *
     * @return descripción del incidente
     */
    public String getDescription() {
        return description;
    }

    /**
     * Obtiene el nivel de severidad de la incidencia.
     *
     * @return severidad tipada
     */
    public IncidentSeverity getSeverity() {
        return severity;
    }
}
