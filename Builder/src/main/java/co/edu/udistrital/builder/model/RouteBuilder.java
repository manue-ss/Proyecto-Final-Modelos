package co.edu.udistrital.builder.model;

import java.time.LocalTime;

/**
 * Interfaz Builder del patrón GoF que define los pasos de construcción de una
 * ruta de despacho expreso.
 */
public interface RouteBuilder {

    /**
     * Reinicia el estado interno del constructor para iniciar una nueva ruta.
     *
     * @return este mismo constructor
     */
    RouteBuilder reset();

    /**
     * Define la estación de origen de la ruta.
     *
     * @param origin nombre de la estación de origen
     *
     * @return este mismo constructor
     */
    RouteBuilder setOrigin(String origin);

    /**
     * Agrega una parada intermedia al itinerario según el perfil del
     * constructor.
     *
     * @param stop nombre de la parada intermedia
     *
     * @return este mismo constructor
     */
    RouteBuilder addStop(String stop);

    /**
     * Define la estación final de destino de la ruta.
     *
     * @param destination nombre de la estación de destino
     *
     * @return este mismo constructor
     */
    RouteBuilder setDestination(String destination);

    /**
     * Configura la hora de salida y la frecuencia de despacho.
     *
     * @param departureTime    hora de salida programada
     * @param frequencyMinutes frecuencia en minutos
     *
     * @return este mismo constructor
     */
    RouteBuilder setSchedule(LocalTime departureTime, int frequencyMinutes);

    /**
     * Configura la política de transbordo aplicable a la ruta.
     *
     * @param transferPolicy política de transbordo
     *
     * @return este mismo constructor
     */
    RouteBuilder setTransferPolicy(TransferPolicy transferPolicy);

    /**
     * Construye y valida el producto final inmutable {@link ExpressRoute}.
     *
     * @return ruta expreso construida y validada
     */
    ExpressRoute build();

    /**
     * Retorna el nombre del perfil de servicio que produce este constructor.
     *
     * @return nombre del perfil de servicio
     */
    String getProfileName();
}
