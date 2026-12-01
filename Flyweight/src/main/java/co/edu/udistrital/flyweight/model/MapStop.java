package co.edu.udistrital.flyweight.model;

/**
 * Contexto del patrón Flyweight que representa una parada o vehículo concreto
 * en el mapa. Almacena únicamente el estado extrínseco y mantiene una
 * referencia al {@link IStopType} compartido.
 */
public final class MapStop implements IMapStop {

    private final String unitCode;
    private double x;
    private double y;
    private final IStopType stopType;

    /**
     * Crea una parada o vehículo en el mapa asociando su estado extrínseco a un
     * Flyweight.
     *
     * @param unitCode código único de la unidad o parada
     * @param x        coordenada horizontal inicial
     * @param y        coordenada vertical inicial
     * @param stopType referencia al Flyweight compartido
     * @throws IllegalArgumentException si los parámetros son inválidos o
     *                                  {@code stopType} es nulo
     */
    MapStop(String unitCode, double x, double y, IStopType stopType) {
        if (stopType == null) {
            throw new IllegalArgumentException(
                    "El tipo compartido (StopType) no puede ser nulo.");
        }

        this.unitCode = ModelValidator.requireNonBlank(unitCode,
                "código de unidad");
        this.x = ModelValidator.requireFinite(x, "x");
        this.y = ModelValidator.requireFinite(y, "y");
        this.stopType = stopType;
    }

    /**
     * Actualiza las coordenadas extrínsecas de la unidad dentro del modelo.
     *
     * @param newX nueva coordenada horizontal
     * @param newY nueva coordenada vertical
     * @throws IllegalArgumentException si alguna coordenada no es finita
     */
    void updatePosition(double newX, double newY) {
        this.x = ModelValidator.requireFinite(newX, "x");
        this.y = ModelValidator.requireFinite(newY, "y");
    }

    @Override
    public String getUnitCode() {
        return unitCode;
    }

    @Override
    public double getX() {
        return x;
    }

    @Override
    public double getY() {
        return y;
    }

    @Override
    public IStopType getStopType() {
        return stopType;
    }

    @Override
    public double distanceTo(double targetX, double targetY) {
        double validX = ModelValidator.requireFinite(targetX, "x");
        double validY = ModelValidator.requireFinite(targetY, "y");
        return Math.hypot(validX - x, validY - y);
    }
}
