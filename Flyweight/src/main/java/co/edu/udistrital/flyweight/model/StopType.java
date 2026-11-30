package co.edu.udistrital.flyweight.model;

/**
 * Flyweight concreto e inmutable que encapsula el estado intrínseco compartido
 * entre múltiples paradas o vehículos del mismo tipo en el mapa.
 */
public final class StopType implements IStopType {

    private final String typeKey;
    private final String category;
    private final String iconName;
    private final String lineColor;
    private final int standardCapacity;

    /**
     * Construye una instancia inmutable de tipo de parada o vehículo.
     *
     * @param typeKey clave única identificadora del tipo
     * @param category categoría operativa del elemento
     * @param iconName nombre del ícono compartido
     * @param lineColor color de la línea en el tablero
     * @param standardCapacity capacidad estándar de pasajeros
     * @throws IllegalArgumentException si algún texto es nulo/vacío o la capacidad no es positiva
     */
    public StopType(
            String typeKey,
            String category,
            String iconName,
            String lineColor,
            int standardCapacity) {
        this.typeKey = ModelValidator.requireNonBlank(typeKey, "clave de tipo");
        this.category = ModelValidator.requireNonBlank(category, "categoría");
        this.iconName = ModelValidator.requireNonBlank(iconName, "ícono");
        this.lineColor = ModelValidator.requireNonBlank(lineColor, "color de línea");
        this.standardCapacity = ModelValidator.requirePositive(standardCapacity, "capacidad estándar");
    }

    @Override
    public String getTypeKey() {
        return typeKey;
    }

    @Override
    public String getCategory() {
        return category;
    }

    @Override
    public String getIconName() {
        return iconName;
    }

    @Override
    public String getLineColor() {
        return lineColor;
    }

    @Override
    public int getStandardCapacity() {
        return standardCapacity;
    }

    @Override
    public StopRenderData renderAt(String unitCode, double x, double y) {
        String validUnitCode = ModelValidator.requireNonBlank(unitCode, "código de unidad");
        double validX = ModelValidator.requireFinite(x, "x");
        double validY = ModelValidator.requireFinite(y, "y");
        return new StopRenderData(
                validUnitCode,
                validX,
                validY,
                typeKey,
                category,
                iconName,
                lineColor,
                standardCapacity);
    }
}
