// Archivo: AppConfig.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Proveedor interno de configuración con visibilidad de paquete (package-private).
 * Carga las constantes desde config.properties con caché tipado en memoria.
 */
final class AppConfig {

    private static final String DEFAULT_PROPERTIES_RESOURCE = "/config.properties";
    private static final Properties PROPERTIES = new Properties();
    private static final Map<String, Integer> INT_CACHE = new HashMap<>();
    private static final Map<String, Double> DOUBLE_CACHE = new HashMap<>();

    static {
        loadDefaultProperties();
    }

    private AppConfig() {
    }

    static void loadDefaultProperties() {
        try (InputStream input = AppConfig.class.getResourceAsStream(DEFAULT_PROPERTIES_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException(
                        "No se encontró el archivo de configuración " + DEFAULT_PROPERTIES_RESOURCE + " en el classpath.");
            }
            resetAndLoad(input);
        } catch (IOException e) {
            throw new IllegalStateException("Error al leer el archivo config.properties: " + e.getMessage(), e);
        }
    }

    static void loadFromExternalFile(String externalFilePath) {
        if (externalFilePath == null || externalFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo properties no puede ser nula ni vacía.");
        }
        try (InputStream input = new FileInputStream(externalFilePath.trim())) {
            resetAndLoad(input);
        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "No se pudo cargar el archivo properties externo: " + externalFilePath, e);
        }
    }

    private static void resetAndLoad(InputStream input) throws IOException {
        PROPERTIES.clear();
        INT_CACHE.clear();
        DOUBLE_CACHE.clear();
        PROPERTIES.load(input);
    }

    static String getString(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("La clave de propiedad no puede ser nula ni vacía.");
        }
        String normalizedKey = key.trim();
        String value = PROPERTIES.getProperty(normalizedKey);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Propiedad no encontrada o vacía en config.properties: " + normalizedKey);
        }
        return value.trim();
    }

    static int getInt(String key) {
        String normalizedKey = (key != null) ? key.trim() : "";
        Integer cached = INT_CACHE.get(normalizedKey);
        if (cached != null) {
            return cached;
        }
        String raw = getString(normalizedKey);
        try {
            int parsed = Integer.parseInt(raw);
            INT_CACHE.put(normalizedKey, parsed);
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "La propiedad '" + normalizedKey + "' no contiene un entero válido: " + raw);
        }
    }

    static double getDouble(String key) {
        String normalizedKey = (key != null) ? key.trim() : "";
        Double cached = DOUBLE_CACHE.get(normalizedKey);
        if (cached != null) {
            return cached;
        }
        String raw = getString(normalizedKey);
        try {
            double parsed = Double.parseDouble(raw);
            DOUBLE_CACHE.put(normalizedKey, parsed);
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "La propiedad '" + normalizedKey + "' no contiene un decimal válido: " + raw);
        }
    }

    static String getLineDelimiter() {
        return getString("format.line.delimiter");
    }
}
