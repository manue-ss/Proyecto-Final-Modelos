package co.edu.udistrital.flyweight.model;

import java.util.List;

/**
 * Contrato de fábrica Flyweight encargada de crear y reutilizar instancias
 * compartidas de {@link IStopType}.
 */
public interface IStopTypeFactory {

    /**
     * Obtiene una instancia compartida de {@link IStopType} para la clave dada,
     * creándola en el caché si aún no existe.
     *
     * @param key              clave única del tipo
     * @param category         categoría operativa
     * @param iconName         nombre del ícono
     * @param lineColor        color de la línea
     * @param standardCapacity capacidad estándar
     *
     * @return instancia compartida en caché
     */
    IStopType getStopType(
            String key,
            String category,
            String iconName,
            String lineColor,
            int standardCapacity);

    /**
     * Recupera un tipo ya registrado a partir de su clave.
     *
     * @param key clave del tipo existente
     *
     * @return instancia compartida en caché
     *
     * @throws IllegalArgumentException si la clave es nula/vacía o no existe en
     *                                  el caché
     */
    IStopType getRegisteredType(String key);

    /**
     * Indica si existe un tipo registrado para la clave indicada.
     *
     * @param key clave a consultar
     *
     * @return {@code true} si el tipo está en caché
     */
    boolean containsType(String key);

    /**
     * Retorna la cantidad de instancias únicas de Flyweight almacenadas en
     * caché.
     *
     * @return número de tipos únicos
     */
    int getUniqueTypeCount();

    /**
     * Retorna una vista inmutable de todos los tipos únicos registrados.
     *
     * @return lista inmutable de tipos Flyweight
     */
    List<IStopType> getRegisteredTypes();
}
