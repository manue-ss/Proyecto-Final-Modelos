package co.edu.udistrital.flyweight.model;

/**
 * Contexto del patrón Flyweight que representa una parada o vehículo concreto en el mapa.
 * Almacena únicamente el estado extrínseco (código de unidad y coordenadas) y mantiene
 * una referencia al {@link IStopType} compartido.
 */
public class MapStop {

    private final String unitCode;
    private double x;
    private double y;
    private final IStopType stopType;

    /**
     * Crea una parada o vehículo en el mapa asociando su estado extrínseco a un Flyweight.
     *
     * @param unitCode código único de la unidad o parada
     * @param x coordenada horizontal inicial
     * @param y coordenada vertical inicial
     * @param stopType referencia al Flyweight compartido
     * @throws IllegalArgumentException si los parámetros son inválidos o {@code stopType} es nulo
     */
    public MapStop(String unitCode, double x, double y, IStopType stopType) {
        if (stopType == null) {
            throw new IllegalArgumentException("El tipo compartido (StopType) no puede ser nulo.");
        }
        this.unitCode = ModelValidator.requireNonBlank(unitCode, "código de unidad");
        this.x = ModelValidator.requireFinite(x, "x");
        this.y = ModelValidator.requireFinite(y, "y");
        this.stopType = stopType;
    }

    /**
     * Obtiene el código único de la unidad o parada.
     *
     * @return código de unidad
     */
    public String getUnitCode() {
        return unitCode;
    }

    /**
     * Obtiene la coordenada horizontal actual.
     *
     * @return coordenada X
     */
    public double getX() {
        return x;
    }

    /**
     * Obtiene la coordenada vertical actual.
     *
     * @return coordenada Y
     */
    public double getY() {
        return y;
    }

    /**
     * Obtiene la referencia al Flyweight compartido.
     *
     * @return tipo compartido de parada o vehículo
     */
    public IStopType getStopType() {
        return stopType;
    }

    /**
     * Actualiza las coordenadas extrínsecas de la unidad en tiempo real.
     *
     * @param newX nueva coordenada horizontal
     * @param newY nueva coordenada vertical
     * @throws IllegalArgumentException si alguna coordenada no es finita
     */
    public void updatePosition(double newX, double newY) {
        this.x = ModelValidator.requireFinite(newX, "x");
        this.y = ModelValidator.requireFinite(newY, "y");
    }

    /**
     * Genera los datos completos de renderizado delegando la combinación
     * de estado intrínseco y extrínseco al Flyweight.
     *
     * @return DTO con los datos listos para presentación
     */
    public StopRenderData toRenderData() {
        return stopType.renderAt(unitCode, x, y);
    }
}
