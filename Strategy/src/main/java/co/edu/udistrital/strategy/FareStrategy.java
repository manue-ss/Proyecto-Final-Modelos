package co.edu.udistrital.strategy;

/**
 * Interfaz estrategia del patron Strategy para calcular la tarifa de un viaje
 * urbano segun distintas reglas intercambiables.
 */
public interface FareStrategy {

    /**
     * Delimitador de campos utilizado en las salidas crudas del modulo.
     */
    String FIELD_DELIMITER = "|";

    /**
     * Calcula el valor de la tarifa para un viaje dado.
     *
     * @param distanceKm distancia recorrida en kilometros (debe ser mayor o
     *                   igual a cero)
     * @param zones      cantidad de zonas atravesadas (debe ser mayor o igual a
     *                   cero)
     * @return valor calculado de la tarifa en pesos
     * @throws IllegalArgumentException si {@code distanceKm < 0} o
     *                                  {@code zones < 0}
     */
    double calculateFare(double distanceKm, int zones);

    /**
     * Obtiene el nombre descriptivo de la estrategia de tarifa.
     *
     * @return nombre de la estrategia
     */
    String getStrategyName();
}