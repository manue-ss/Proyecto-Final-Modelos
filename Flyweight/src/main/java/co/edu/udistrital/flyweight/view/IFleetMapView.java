package co.edu.udistrital.flyweight.view;

import co.edu.udistrital.flyweight.model.IMapStop;
import co.edu.udistrital.flyweight.model.IStopType;
import co.edu.udistrital.flyweight.model.MemoryStats;
import java.util.List;

/**
 * Contrato de salida de la vista para presentar los resultados del monitoreo de
 * flota y las métricas de memoria Flyweight al usuario.
 */
public interface IFleetMapView {

    /**
     * Muestra la confirmación de registro de una parada o vehículo junto con el
     * resumen actualizado de memoria.
     *
     * @param stop  parada registrada de solo lectura
     * @param stats métricas actuales de compartición Flyweight
     */
    void showStopRegistered(IMapStop stop, MemoryStats stats);

    /**
     * Muestra el resultado de un registro masivo de unidades compartiendo un
     * mismo tipo.
     *
     * @param createdCount cantidad de unidades creadas en el lote
     * @param typeKey      clave del tipo Flyweight compartido
     * @param stats        métricas actualizadas de memoria
     */
    void showBatchRegistered(int createdCount, String typeKey, MemoryStats stats);

    /**
     * Muestra la confirmación de actualización de coordenadas de una unidad.
     *
     * @param unitCode código de la unidad desplazada
     * @param newX     nueva coordenada horizontal
     * @param newY     nueva coordenada vertical
     */
    void showPositionUpdated(String unitCode, double newX, double newY);

    /**
     * Muestra el listado completo de paradas y vehículos registrados en el
     * mapa.
     *
     * @param stops vista de solo lectura de cada elemento
     */
    void showStopsList(List<IMapStop> stops);

    /**
     * Muestra el catálogo de tipos únicos almacenados en el caché Flyweight.
     *
     * @param types lista de tipos compartidos
     */
    void showUniqueTypes(List<IStopType> types);

    /**
     * Muestra el reporte comparativo entre instancias únicas de
     * {@code StopType} y el total de paradas creadas en el mapa.
     *
     * @param stats métricas de uso de memoria
     */
    void showMemoryStats(MemoryStats stats);

    /**
     * Muestra un mensaje de error controlado al usuario.
     *
     * @param errorMessage descripción del error
     */
    void showError(String errorMessage);
}
