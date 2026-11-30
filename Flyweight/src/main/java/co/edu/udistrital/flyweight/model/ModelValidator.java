package co.edu.udistrital.flyweight.model;

/**
 * Utilidad interna de validación para invariantes de dominio del modelo.
 */
final class ModelValidator {

    private ModelValidator() {
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "El campo '" + fieldName + "' no puede ser nulo ni estar vacío.");
        }
        return value.trim();
    }

    static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(
                    "El campo '" + fieldName + "' debe ser mayor que cero.");
        }
        return value;
    }

    static double requireFinite(double value, String fieldName) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(
                    "La coordenada '" + fieldName + "' debe ser un número finito.");
        }
        return value;
    }
}
