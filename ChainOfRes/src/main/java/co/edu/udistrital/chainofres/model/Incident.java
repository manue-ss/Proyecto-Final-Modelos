package co.edu.udistrital.chainofres.model;

/**
 * Representa una incidencia operativa reportada en una estación o ruta del sistema de transporte.
 * Actúa como la solicitud (Request) que recorre la cadena de responsabilidad.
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
     * @throws IllegalArgumentException si algún campo obligatorio es nulo o está vacío
     */
    public Incident(String code, String location, String description, IncidentSeverity severity) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("El código de la incidencia es obligatorio.");
        }
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("La estación o ruta de la incidencia es obligatoria.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La descripción de la incidencia es obligatoria.");
        }
        if (severity == null) {
            throw new IllegalArgumentException("La severidad de la incidencia no puede ser nula.");
        }
        this.code = code.trim();
        this.location = location.trim();
        this.description = description.trim();
        this.severity = severity;
    }

    /**
     * Crea una incidencia operativa a partir de un nivel numérico de severidad.
     *
     * @param code          código identificador de la incidencia
     * @param location      estación, troncal o ruta donde ocurre el evento
     * @param description   descripción breve de la novedad operativa
     * @param severityLevel nivel numérico de severidad (1 a 3)
     * @throws IllegalArgumentException si algún campo es inválido o la severidad está fuera de rango
     */
    public Incident(String code, String location, String description, int severityLevel) {
        this(code, location, description, IncidentSeverity.fromLevel(severityLevel));
    }

    public String getCode() {
        return code;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public IncidentSeverity getSeverity() {
        return severity;
    }
}
