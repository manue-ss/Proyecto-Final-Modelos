package co.edu.udistrital.prototype;

import java.util.List;

/**
 * Contrato del patrón Prototype para plantillas de programación horaria de
 * corredores, con soporte de clonación profunda, ajuste de intervalo de
 * despacho y gestión de tramos horarios.
 */
interface ScheduleTemplate {

    /**
     * Delimitador de campos utilizado en la representación cruda de la plantilla.
     */
    String FIELD_DELIMITER = "|";

    /**
     * Crea y retorna una copia profunda e independiente de esta plantilla,
     * aislando su lista de tramos y parámetros mutables frente al original.
     *
     * @return nueva instancia clonada de {@link ScheduleTemplate}
     */
    ScheduleTemplate cloneTemplate();

    /**
     * Obtiene la clave identificadora de la plantilla.
     *
     * @return clave de la plantilla
     */
    String getTemplateKey();

    /**
     * Obtiene el nombre descriptivo de la plantilla.
     *
     * @return nombre de la plantilla
     */
    String getTemplateName();

    /**
     * Obtiene el intervalo de despacho configurado en minutos.
     *
     * @return intervalo de despacho en minutos
     */
    int getDispatchIntervalMinutes();

    /**
     * Actualiza el intervalo de despacho en minutos.
     *
     * @param dispatchIntervalMinutes nuevo intervalo mayor que cero
     * @throws IllegalArgumentException si el intervalo es menor o igual a cero
     */
    void setDispatchIntervalMinutes(int dispatchIntervalMinutes);

    /**
     * Obtiene una vista no modificable de los tramos horarios configurados en
     * la plantilla.
     *
     * @return lista inmodificable de {@link TimeSegment}
     */
    List<TimeSegment> getSegments();

    /**
     * Agrega un nuevo tramo horario a la plantilla.
     *
     * @param startTime       hora de inicio del tramo
     * @param endTime         hora de fin del tramo
     * @param corridorSection descripción del tramo del corredor
     * @throws IllegalArgumentException si alguno de los datos es nulo o vacío
     */
    void addSegment(String startTime, String endTime, String corridorSection);

    /**
     * Actualiza la sección del corredor de un tramo existente según su índice.
     *
     * @param index      posición del tramo en la lista
     * @param newSection nueva descripción del tramo no vacía
     * @throws IndexOutOfBoundsException si el índice está fuera del rango válido
     * @throws IllegalArgumentException  si {@code newSection} es nulo o está en blanco
     */
    void updateSegmentSection(int index, String newSection);

    /**
     * Genera la representación cruda de la plantilla separada por
     * {@link #FIELD_DELIMITER}.
     *
     * @return cadena cruda con clave, nombre, intervalo y tramos
     */
    String toRawString();
}