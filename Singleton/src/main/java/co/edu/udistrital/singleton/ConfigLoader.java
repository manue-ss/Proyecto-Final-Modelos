package co.edu.udistrital.singleton;

import co.edu.udistrital.singleton.model.ClockConfig;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Properties;

/**
 * Cargador de configuración externa del reloj operativo desde
 * {@code config.properties}. Lee los parámetros fuera de {@code .model} y
 * entrega un objeto tipado {@link ClockConfig}.
 */
public class ConfigLoader {

    private static final String DEFAULT_RESOURCE_PATH
            = "/co/edu/udistrital/singleton/config.properties";

    private final String resourcePath;

    /**
     * Construye el cargador apuntando al archivo de configuración del
     * subpaquete.
     */
    public ConfigLoader() {
        this(DEFAULT_RESOURCE_PATH);
    }

    /**
     * Construye el cargador para una ruta de recurso específica.
     *
     * @param resourcePath ruta del recurso en el classpath
     */
    public ConfigLoader(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            throw new IllegalArgumentException(
                    "La ruta del archivo de configuración no puede estar vacía.");
        }

        this.resourcePath = resourcePath;
    }

    /**
     * Carga y valida la configuración del reloj operativo desde el recurso
     * externo.
     *
     * @return configuración tipada lista para inyectar al modelo
     */
    public ClockConfig load() {
        Properties properties = new Properties();
        try (InputStream input
                = ConfigLoader.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException(
                        "No se encontró el archivo de configuración: "
                        + resourcePath);
            }
            properties.load(input);
        }
        catch (IOException e) {
            throw new IllegalStateException(
                    "Error al leer el archivo de configuración: "
                    + resourcePath, e);
        }

        LocalTime initialTime = parseTime(properties, "clock.initial.time");
        LocalTime openTime = parseTime(properties, "clock.open.time");
        LocalTime closeTime = parseTime(properties, "clock.close.time");
        long tickIntervalMillis = parsePositiveLong(properties,
                "clock.tick.interval.ms");
        int minutesPerTick = (int) parsePositiveLong(properties,
                "clock.tick.minutes");

        return new ClockConfig(initialTime, openTime, closeTime,
                tickIntervalMillis, minutesPerTick);
    }

    private static LocalTime parseTime(Properties properties, String key) {
        String value = requireProperty(properties, key);
        try {
            return LocalTime.parse(value);
        }
        catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato de hora inválido para '"
                    + key + "': " + value, e);
        }
    }

    private static long parsePositiveLong(Properties properties, String key) {
        String value = requireProperty(properties, key);
        try {
            long parsed = Long.parseLong(value);
            if (parsed <= 0) {
                throw new IllegalArgumentException("La propiedad '" + key
                        + "' debe ser mayor que cero.");
            }
            return parsed;
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor numérico inválido para '"
                    + key + "': " + value, e);
        }
    }

    private static String requireProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Falta la propiedad obligatoria '"
                    + key + "' en config.properties.");
        }
        return value.trim();
    }
}
