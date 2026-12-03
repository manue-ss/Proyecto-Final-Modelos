package co.edu.udistrital.decorator;

import co.edu.udistrital.decorator.model.FareConfig;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Cargador externo al modelo encargado de leer los parámetros tarifarios desde
 * el archivo {@code config.properties} del subpaquete.
 */
public final class ConfigLoader {

    private static final String DEFAULT_RESOURCE_PATH
            = "/co/edu/udistrital/decorator/config.properties";

    private ConfigLoader() {
    }

    /**
     * Carga la configuración tarifaria desde la ruta de recursos por defecto.
     *
     * @return configuración tarifaria inmutable del sistema
     * @throws IllegalStateException si el recurso por defecto no existe o es
     *                               inválido
     */
    public static FareConfig loadDefault() {
        return loadFromResource(DEFAULT_RESOURCE_PATH);
    }

    /**
     * Carga la configuración tarifaria desde un recurso en el classpath.
     *
     * @param resourcePath ruta del recurso {@code .properties}
     * @return configuración tarifaria inmutable del sistema
     * @throws IllegalStateException si el recurso no existe o tiene formato
     *                               inválido
     */
    public static FareConfig loadFromResource(String resourcePath) {
        Properties properties = new Properties();

        try (InputStream stream
                = ConfigLoader.class.getResourceAsStream(resourcePath)) {

            if (stream == null) {
                throw new IllegalStateException(
                        "No se encontró el archivo de configuración: "
                        + resourcePath);
            }

            properties.load(stream);

        }
        catch (IOException ex) {
            throw new IllegalStateException(
                    "Error al leer la configuración tarifaria.", ex);
        }

        return new FareConfig(
                parseDoubleProperty(properties, "fare.base.default"),
                parseDoubleProperty(properties, "fare.surcharge.transfer"),
                parseDoubleProperty(properties, "fare.surcharge.luggage"),
                parseDoubleProperty(properties, "fare.surcharge.night")
        );
    }

    private static double parseDoubleProperty(Properties properties,
            String key) {
        String raw = properties.getProperty(key);
        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException(
                    "Falta la propiedad tarifaria requerida: " + key);
        }
        try {
            return Double.parseDouble(raw.trim());
        }
        catch (NumberFormatException ex) {
            throw new IllegalStateException(
                    "Valor numérico inválido para la propiedad: " + key, ex);
        }
    }
}
