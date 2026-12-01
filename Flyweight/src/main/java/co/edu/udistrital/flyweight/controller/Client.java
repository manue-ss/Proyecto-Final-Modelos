package co.edu.udistrital.flyweight.controller;

import co.edu.udistrital.flyweight.model.IFleetMap;
import co.edu.udistrital.flyweight.model.IMapStop;
import co.edu.udistrital.flyweight.view.IFleetMapView;
import java.util.Locale;

/**
 * Controlador de casos de uso que actúa como puente único entre la vista y el
 * modelo del tablero de flota Flyweight.
 */
public class Client {

    private final IFleetMap fleetMap;
    private final IFleetMapView view;

    /**
     * Construye el controlador inyectando las abstracciones de modelo y vista.
     *
     * @param fleetMap modelo del mapa de flota y paradas
     * @param view     abstracción de salida hacia el usuario
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public Client(IFleetMap fleetMap, IFleetMapView view) {
        if (fleetMap == null || view == null) {
            throw new IllegalArgumentException(
                    "El modelo y la vista son obligatorios para construir Client.");
        }

        this.fleetMap = fleetMap;
        this.view = view;
    }

    /**
     * Registra una parada o vehículo asociándolo a un tipo nuevo o ya existente
     * en caché.
     *
     * @param unitCode         código único de la unidad o parada
     * @param x                coordenada horizontal
     * @param y                coordenada vertical
     * @param typeKey          clave del tipo Flyweight
     * @param category         categoría operativa
     * @param iconName         nombre del ícono
     * @param lineColor        color de la línea
     * @param standardCapacity capacidad estándar
     */
    public void registerStopWithType(
            String unitCode,
            double x,
            double y,
            String typeKey,
            String category,
            String iconName,
            String lineColor,
            int standardCapacity) {
        try {
            IMapStop stop = fleetMap.addStop(
                    unitCode,
                    x,
                    y,
                    typeKey,
                    category,
                    iconName,
                    lineColor,
                    standardCapacity);
            view.showStopRegistered(stop, fleetMap.getMemoryStats());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
    }

    /**
     * Registra una parada o vehículo reutilizando un tipo ya almacenado en el
     * caché.
     *
     * @param unitCode código único de la unidad o parada
     * @param x        coordenada horizontal
     * @param y        coordenada vertical
     * @param typeKey  clave del tipo previamente registrado
     */
    public void registerStopWithExistingType(
            String unitCode,
            double x,
            double y,
            String typeKey) {
        try {
            IMapStop stop = fleetMap.addStopWithExistingType(
                    unitCode, x, y, typeKey);
            view.showStopRegistered(stop, fleetMap.getMemoryStats());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
    }

    /**
     * Registra un lote consecutivo de paradas o vehículos compartiendo una
     * misma instancia Flyweight.
     *
     * @param typeKey          clave del tipo Flyweight
     * @param category         categoría operativa
     * @param iconName         nombre del ícono
     * @param lineColor        color de la línea
     * @param standardCapacity capacidad estándar
     * @param unitPrefix       prefijo para generar códigos de unidad únicos
     * @param count            cantidad de elementos a crear en el lote
     * @param startX           coordenada X inicial
     * @param startY           coordenada Y inicial
     * @param stepX            incremento en X por cada elemento
     * @param stepY            incremento en Y por cada elemento
     */
    public void registerBatchStops(
            String typeKey,
            String category,
            String iconName,
            String lineColor,
            int standardCapacity,
            String unitPrefix,
            int count,
            double startX,
            double startY,
            double stepX,
            double stepY) {
        try {
            if (unitPrefix == null || unitPrefix.isBlank()) {
                throw new IllegalArgumentException(
                        "El prefijo de unidad no puede ser nulo ni estar vacío.");
            }
            if (count <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad del lote debe ser mayor que cero.");
            }

            String cleanPrefix = unitPrefix.trim();
            fleetMap.addStop(
                    cleanPrefix + "-1",
                    startX,
                    startY,
                    typeKey,
                    category,
                    iconName,
                    lineColor,
                    standardCapacity);

            for (int i = 2; i <= count; i++) {
                String code = cleanPrefix + "-" + i;
                fleetMap.addStopWithExistingType(
                        code,
                        startX + (i - 1) * stepX,
                        startY + (i - 1) * stepY,
                        typeKey);
            }
            view.showBatchRegistered(
                    count,
                    typeKey.trim().toUpperCase(Locale.ROOT),
                    fleetMap.getMemoryStats());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
    }

    /**
     * Actualiza las coordenadas extrínsecas de una parada o vehículo en tiempo
     * real.
     *
     * @param unitCode código de la unidad
     * @param newX     nueva coordenada horizontal
     * @param newY     nueva coordenada vertical
     */
    public void updateStopPosition(String unitCode, double newX, double newY) {
        try {
            fleetMap.updateStopPosition(unitCode, newX, newY);
            view.showPositionUpdated(
                    unitCode.trim().toUpperCase(Locale.ROOT),
                    newX,
                    newY);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
    }

    /**
     * Solicita la visualización de todas las paradas y vehículos registrados en
     * el mapa.
     */
    public void showAllStops() {
        view.showStopsList(fleetMap.getStops());
    }

    /**
     * Solicita la visualización de los tipos únicos almacenados en el caché
     * Flyweight.
     */
    public void showUniqueTypes() {
        view.showUniqueTypes(fleetMap.getUniqueTypes());
    }

    /**
     * Solicita el reporte comparativo de instancias únicas frente al total de
     * paradas.
     */
    public void showMemoryReport() {
        view.showMemoryStats(fleetMap.getMemoryStats());
    }
}
