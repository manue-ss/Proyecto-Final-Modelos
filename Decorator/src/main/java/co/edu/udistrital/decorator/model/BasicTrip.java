package co.edu.udistrital.decorator.model;

/**
 * Componente concreto del patrón Decorator que modela un viaje urbano con
 * tarifa base sin recargos adicionales.
 */
public class BasicTrip implements UrbanTrip {

    private final String routeName;
    private final double baseFare;

    /**
     * Construye un viaje urbano base validando el nombre de ruta y la tarifa.
     *
     * @param routeName nombre o código de la ruta urbana
     * @param baseFare  tarifa base del pasaje (mayor o igual a cero)
     * @throws IllegalArgumentException si la ruta es nula/vacía o la tarifa es
     *                                  inválida
     */
    public BasicTrip(String routeName, double baseFare) {
        if (routeName == null || routeName.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la ruta no puede ser nulo ni vacío.");
        }
        if (Double.isNaN(baseFare) || Double.isInfinite(baseFare)
                || baseFare < 0.0) {
            throw new IllegalArgumentException(
                    "La tarifa base no puede ser negativa ni inválida.");
        }

        this.routeName = routeName.trim();
        this.baseFare = baseFare;
    }

    /**
     * Obtiene el nombre de la ruta asociada al viaje.
     *
     * @return nombre de la ruta
     */
    public String getRouteName() {
        return routeName;
    }

    @Override
    public double getCost() {
        return baseFare;
    }

    @Override
    public String getDescription() {
        return "Pasaje urbano base (Ruta " + routeName + ")";
    }
}
