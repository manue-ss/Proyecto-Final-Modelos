package co.edu.udistrital.prototype;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementación base abstracta para plantillas de programación horaria que
 * centraliza la validación de datos, la gestión de tramos y la copia profunda
 * de la colección de {@link TimeSegment}.
 */
abstract class AbstractScheduleTemplate implements ScheduleTemplate {

    private final String templateKey;
    private final String templateName;
    private int dispatchIntervalMinutes;
    private final List<TimeSegment> segments;

    /**
     * Inicializa los atributos comunes de una plantilla realizando copias
     * defensivas de los tramos iniciales suministrados.
     *
     * @param templateKey           clave no vacía de la plantilla
     * @param templateName          nombre no vacío de la plantilla
     * @param dispatchIntervalMinutes intervalo de despacho en minutos (mayor que 0)
     * @param initialSegments       lista opcional de tramos iniciales
     * @throws IllegalArgumentException si la clave o el nombre están vacíos o el
     *                                  intervalo es menor o igual a cero
     */
    protected AbstractScheduleTemplate(
            String templateKey,
            String templateName,
            int dispatchIntervalMinutes,
            List<TimeSegment> initialSegments
    ) {
        this.templateKey = validateNonBlank(templateKey, "Clave de plantilla");
        this.templateName = validateNonBlank(templateName, "Nombre de plantilla");
        this.dispatchIntervalMinutes = validateInterval(dispatchIntervalMinutes);
        this.segments = new ArrayList<>();
        if (initialSegments != null) {
            for (TimeSegment segment : initialSegments) {
                if (segment != null) {
                    this.segments.add(segment.copy());
                }
            }
        }
    }

    /**
     * Construye una nueva lista con copias independientes de cada
     * {@link TimeSegment} de esta plantilla.
     *
     * @return lista clonada de tramos horarios
     */
    protected List<TimeSegment> deepCopySegments() {
        List<TimeSegment> copied = new ArrayList<>(this.segments.size());
        for (TimeSegment segment : this.segments) {
            copied.add(segment.copy());
        }
        return copied;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTemplateKey() {
        return templateKey;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTemplateName() {
        return templateName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getDispatchIntervalMinutes() {
        return dispatchIntervalMinutes;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setDispatchIntervalMinutes(int dispatchIntervalMinutes) {
        this.dispatchIntervalMinutes = validateInterval(dispatchIntervalMinutes);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<TimeSegment> getSegments() {
        return Collections.unmodifiableList(segments);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addSegment(String startTime, String endTime, String corridorSection) {
        segments.add(new TimeSegment(startTime, endTime, corridorSection));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void updateSegmentSection(int index, String newSection) {
        if (index < 0 || index >= segments.size()) {
            throw new IndexOutOfBoundsException("Índice de tramo fuera de rango: " + index);
        }
        segments.get(index).setCorridorSection(newSection);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toRawString() {
        StringBuilder sb = new StringBuilder();
        sb.append(templateKey).append(FIELD_DELIMITER)
                .append(templateName).append(FIELD_DELIMITER)
                .append("Intervalo: ").append(dispatchIntervalMinutes).append(" min").append(FIELD_DELIMITER)
                .append("Tramos: ");

        if (segments.isEmpty()) {
            sb.append("Ninguno");
        } else {
            for (int i = 0; i < segments.size(); i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(segments.get(i).toRawString());
            }
        }
        return sb.toString();
    }

    /**
     * Valida que el intervalo de despacho sea estrictamente mayor que cero.
     *
     * @param intervalMinutes intervalo en minutos a validar
     * @return intervalo válido
     * @throws IllegalArgumentException si {@code intervalMinutes <= 0}
     */
    protected static int validateInterval(int intervalMinutes) {
        if (intervalMinutes <= 0) {
            throw new IllegalArgumentException("El intervalo de despacho debe ser mayor que 0.");
        }
        return intervalMinutes;
    }

    /**
     * Valida que un texto no sea nulo ni esté en blanco y lo devuelve recortado.
     *
     * @param value     cadena a validar
     * @param fieldName nombre del campo en caso de error
     * @return cadena válida y recortada
     * @throws IllegalArgumentException si {@code value} es nulo o está en blanco
     */
    protected static String validateNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " no puede ser nulo o vacío.");
        }
        return value.trim();
    }
}