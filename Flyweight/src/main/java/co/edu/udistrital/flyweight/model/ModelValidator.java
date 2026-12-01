package co.edu.udistrital.flyweight.model;

/**
 * Utilidad interna de validación para invariantes de dominio del modelo.
 */
final class ModelValidator {

    /**
     * Constructor privado para evitar la instanciación de la clase utilitaria.
     */
    private ModelValidator() {
    }

    /**
     * Valida que una cadena no sea nula ni esté vacía y la retorna sin espacios extremos.
     */
    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "El campo '" + fieldName + "' no puede ser nulo ni estar vacío.");
        }
        return value.trim();
    }

    /**
     * Valida que un valor entero sea estrictamente mayor que cero.
     */
    static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(
                    "El campo '" + fieldName + "' debe ser mayor que cero.");
        }
        return value;
    }

    /**
     * Valida que una coordenada numérica sea un valor decimal finito.
     */
    static double requireFinite(double value, String fieldName) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(
                    "La coordenada '" + fieldName + "' debe ser un número finito.");
        }
        return value;
    }
}
