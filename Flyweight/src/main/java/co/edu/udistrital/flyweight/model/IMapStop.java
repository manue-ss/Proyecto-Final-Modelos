package co.edu.udistrital.flyweight.model;

/**
 * Contrato sellado de solo lectura para consultar una parada o vehículo
 * ubicado en el mapa de flota sin exponer mutadores de estado.
 */
public sealed interface IMapStop permits MapStop {

    /**
     * Obtiene el código único de la unidad o parada.
     *
     * @return código de unidad
     */
    String getUnitCode();

    /**
     * Obtiene la coordenada horizontal actual en el mapa.
     *
     * @return coordenada X
     */
    double getX();

    /**
     * Obtiene la coordenada vertical actual en el mapa.
     *
     * @return coordenada Y
     */
    double getY();

    /**
     * Obtiene la instancia Flyweight compartida con los atributos intrínsecos.
     *
     * @return tipo compartido de parada o vehículo
     */
    IStopType getStopType();

    /**
     * Calcula la distancia euclidiana desde esta unidad hasta un punto objetivo.
     *
     * @param targetX coordenada horizontal destino
     * @param targetY coordenada vertical destino
     * @return distancia euclidiana hacia el punto indicado
     */
    double distanceTo(double targetX, double targetY);
}
