package co.edu.udistrital.composite;

/**
 * Componente uniforme del patron Composite que representa cualquier elemento
 * de la red de transporte (anden, estacion o zona tarifaria) para consultar
 * aforo maximo, ocupacion actual y porcentaje de saturacion de forma
 * recursiva.
 */
public interface NetworkElement {

    /**
     * Delimitador de campos utilizado en las cadenas crudas del modulo.
     */
    String FIELD_DELIMITER = "|";

    /**
     * Obtiene el nombre o identificador del elemento de la red.
     *
     * @return nombre del elemento
     */
    String getName();

    /**
     * Calcula el aforo maximo acumulado del elemento (o de sus subelementos).
     *
     * @return capacidad maxima en numero de pasajeros
     */
    int getMaxCapacity();

    /**
     * Calcula la ocupacion actual acumulada del elemento (o de sus subelementos).
     *
     * @return ocupacion actual en numero de pasajeros
     */
    int getCurrentOccupancy();

    /**
     * Calcula el porcentaje de saturacion del elemento en el rango de 0.0 a
     * 100.0. Si la capacidad maxima es cero, retorna 0.0.
     *
     * @return porcentaje de saturacion
     */
    default double getSaturationPercentage() {
        int capacity = getMaxCapacity();
        if (capacity <= 0) {
            return 0.0;
        }
        return (getCurrentOccupancy() * 100.0) / capacity;
    }

    /**
     * Agrega un subelemento hijo cuando el componente soporta composicion.
     *
     * @param child subelemento a agregar
     * @throws IllegalArgumentException si {@code child} es nulo
     * @throws UnsupportedOperationException si el elemento es una hoja (anden)
     */
    default void addChild(NetworkElement child) {
        throw new UnsupportedOperationException(
                "El elemento '" + getName() + "' no soporta subelementos."
        );
    }

    /**
     * Elimina un subelemento hijo cuando el componente soporta composicion.
     *
     * @param child subelemento a eliminar
     * @return {@code true} si el elemento existia y fue eliminado
     * @throws UnsupportedOperationException si el elemento es una hoja (anden)
     */
    default boolean removeChild(NetworkElement child) {
        throw new UnsupportedOperationException(
                "El elemento '" + getName() + "' no soporta subelementos."
        );
    }

    /**
     * Genera la representacion cruda delimitada por {@link #FIELD_DELIMITER}
     * con el resumen de aforo, ocupacion y saturacion.
     *
     * @return cadena cruda sin saltos de linea incrustados
     */
    String toRawString();
}