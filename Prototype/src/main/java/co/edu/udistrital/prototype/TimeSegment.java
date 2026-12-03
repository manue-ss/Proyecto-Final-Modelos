package co.edu.udistrital.prototype;

import java.util.Objects;

/**
 * Representa un tramo horario mutable dentro de una plantilla de programación
 * de corredores, definido por una hora de inicio, una hora de fin y una sección
 * o tramo del corredor.
 */
class TimeSegment {

    private String startTime;
    private String endTime;
    private String corridorSection;

    /**
     * Crea un tramo horario validando que ninguno de sus campos sea nulo o
     * esté en blanco.
     *
     * @param startTime       hora de inicio del tramo
     * @param endTime         hora de fin del tramo
     * @param corridorSection nombre o descripción del tramo del corredor
     * @throws IllegalArgumentException si alguno de los parámetros es nulo o vacío
     */
    TimeSegment(String startTime, String endTime, String corridorSection) {
        this.startTime = validateNonBlank(startTime, "Hora de inicio");
        this.endTime = validateNonBlank(endTime, "Hora de fin");
        this.corridorSection = validateNonBlank(corridorSection, "Tramo del corredor");
    }

    /**
     * Crea una copia independiente de este tramo horario para garantizar la
     * clonación profunda de las plantillas.
     *
     * @return nueva instancia de {@link TimeSegment} con los mismos valores
     */
    TimeSegment copy() {
        return new TimeSegment(this.startTime, this.endTime, this.corridorSection);
    }

    /**
     * Obtiene la hora de inicio del tramo.
     *
     * @return hora de inicio sin espacios sobrantes
     */
    String getStartTime() {
        return startTime;
    }

    /**
     * Actualiza la hora de inicio del tramo.
     *
     * @param startTime nueva hora de inicio no vacía
     * @throws IllegalArgumentException si {@code startTime} es nulo o está en blanco
     */
    void setStartTime(String startTime) {
        this.startTime = validateNonBlank(startTime, "Hora de inicio");
    }

    /**
     * Obtiene la hora de fin del tramo.
     *
     * @return hora de fin sin espacios sobrantes
     */
    String getEndTime() {
        return endTime;
    }

    /**
     * Actualiza la hora de fin del tramo.
     *
     * @param endTime nueva hora de fin no vacía
     * @throws IllegalArgumentException si {@code endTime} es nulo o está en blanco
     */
    void setEndTime(String endTime) {
        this.endTime = validateNonBlank(endTime, "Hora de fin");
    }

    /**
     * Obtiene la sección o tramo del corredor asociada.
     *
     * @return descripción del tramo del corredor
     */
    String getCorridorSection() {
        return corridorSection;
    }

    /**
     * Actualiza la sección o tramo del corredor asociada.
     *
     * @param corridorSection nueva descripción del tramo no vacía
     * @throws IllegalArgumentException si {@code corridorSection} es nulo o está en blanco
     */
    void setCorridorSection(String corridorSection) {
        this.corridorSection = validateNonBlank(corridorSection, "Tramo del corredor");
    }

    /**
     * Devuelve la representación textual cruda del tramo horario.
     *
     * @return cadena con formato {@code inicio-fin (tramo)}
     */
    String toRawString() {
        return startTime + "-" + endTime + " (" + corridorSection + ")";
    }

    /**
     * Valida que una cadena no sea nula ni esté vacía o compuesta solo por
     * espacios, retornándola recortada.
     *
     * @param value     valor a validar
     * @param fieldName nombre del campo para el mensaje de error
     * @return cadena validada y recortada
     * @throws IllegalArgumentException si {@code value} es nulo o está en blanco
     */
    private static String validateNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " no puede ser nulo o vacío.");
        }
        return value.trim();
    }

    /**
     * Compara este tramo con otro objeto por igualdad en hora de inicio, hora de
     * fin y tramo del corredor.
     *
     * @param o objeto con el cual comparar
     * @return {@code true} si ambos representan el mismo tramo horario
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TimeSegment other)) {
            return false;
        }
        return Objects.equals(startTime, other.startTime)
                && Objects.equals(endTime, other.endTime)
                && Objects.equals(corridorSection, other.corridorSection);
    }

    /**
     * Calcula el código hash a partir de los atributos del tramo horario.
     *
     * @return valor hash del tramo
     */
    @Override
    public int hashCode() {
        return Objects.hash(startTime, endTime, corridorSection);
    }
}