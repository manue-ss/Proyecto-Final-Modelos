package co.edu.udistrital.decorator;

import co.edu.udistrital.decorator.model.FareConfig;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Cargador externo al modelo encargado de leer los parámetros tarifarios desde
 * el archivo {@code config.properties} del subpaquete.
 */
public final class FareConfigLoader {

    private static final String DEFAULT_RESOURCE_PATH = "/co/edu/udistrital/decorator/config.properties";
    private static final String KEY_BASE_FARE = "fare.base.default";
    private static final String KEY_TRANSFER = "fare.surcharge.transfer";
    private static final String KEY_LUGGAGE = "fare.surcharge.luggage";
    private static final String KEY_NIGHT = "fare.surcharge.night";

    private FareConfigLoader() {
    }

    /**
     * Carga la configuración tarifaria desde la ruta de recursos por defecto.
     *
     * @return configuración tarifaria inmutable
     */
    public static FareConfig loadDefault() {
        return loadFromResource(DEFAULT_RESOURCE_PATH);
    }

    /**
     * Carga la configuración tarifaria desde un recurso en el classpath.
     *
     * @param resourcePath ruta del recurso {@code .properties}
     * @return configuración tarifaria inmutable
     * @throws IllegalStateException si el recurso no existe o tiene formato inválido
     */
    public static FareConfig loadFromResource(String resourcePath) {
        Properties properties = new Properties();
        try (InputStream stream = FareConfigLoader.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("No se encontró el archivo de configuración: " + resourcePath);
            }
            properties.load(stream);
        } catch (IOException ex) {
            throw new IllegalStateException("Error al leer la configuración tarifaria.", ex);
        }

        return new FareConfig(
                parseDoubleProperty(properties, KEY_BASE_FARE),
                parseDoubleProperty(properties, KEY_TRANSFER),
                parseDoubleProperty(properties, KEY_LUGGAGE),
                parseDoubleProperty(properties, KEY_NIGHT)
        );
    }

    private static double parseDoubleProperty(Properties properties, String key) {
        String raw = properties.getProperty(key);
        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException("Falta la propiedad tarifaria requerida: " + key);
        }
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("Valor numérico inválido para la propiedad: " + key, ex);
        }
    }
}
